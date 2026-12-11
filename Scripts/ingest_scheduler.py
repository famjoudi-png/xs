#!/usr/bin/env python3
"""Daily ingest scheduler - runs ingest.py for RAG updates."""
import subprocess, sys, json
import os
import tempfile
import time
import threading
import queue

project_root = str(Path(__file__).resolve().parents[1])
python_exe = str(Path(__file__).resolve().parents[1] / "python_embed" / "python.exe")

# Write wrapper script to a temp file to avoid encoding issues
wrapper_code = """import os
import sys
from pathlib import Path
os.chdir(r'{project_root}')
sys.path.insert(0, r'{project_root}')
exec(open(r'{project_root}\\ingest.py', encoding='utf-8').read())
""".format(project_root=project_root)

with tempfile.NamedTemporaryFile(mode='w', suffix='.py', delete=False, encoding='utf-8') as f:
    f.write(wrapper_code)
    wrapper_path = f.name

env = os.environ.copy()
env['PYTHONIOENCODING'] = 'utf-8'

stdout_queue = queue.Queue()
stderr_queue = queue.Queue()
stdout_lines = []
stderr_lines = []

def read_stream(stream, q, prefix):
    for line in iter(stream.readline, ''):
        q.put((prefix, line))
    stream.close()

try:
    proc = subprocess.Popen(
        [python_exe, wrapper_path],
        stdout=subprocess.PIPE,
        stderr=subprocess.PIPE,
        env=env,
        encoding='utf-8',
        errors='replace',
        bufsize=1
    )

    # Start reader threads
    stdout_thread = threading.Thread(target=read_stream, args=(proc.stdout, stdout_queue, "stdout"))
    stderr_thread = threading.Thread(target=read_stream, args=(proc.stderr, stderr_queue, "stderr"))
    stdout_thread.daemon = True
    stderr_thread.daemon = True
    stdout_thread.start()
    stderr_thread.start()

    last_output_time = time.time()
    
    while True:
        retcode = proc.poll()
        if retcode is not None:
            break
        
        def safe_print(msg):
            try:
                print(msg, flush=True)
            except UnicodeEncodeError:
                print(msg.encode('ascii', 'replace').decode('ascii'), flush=True)
        
        # Process available output
        try:
            prefix, line = stdout_queue.get_nowait()
            stdout_lines.append(line)
            safe_print(f"[ingest] {line.rstrip()}")
            last_output_time = time.time()
        except queue.Empty:
            pass
        
        try:
            prefix, line = stderr_queue.get_nowait()
            stderr_lines.append(line)
            safe_print(f"[ingest] {line.rstrip()}")
            last_output_time = time.time()
        except queue.Empty:
            pass
        
        # Heartbeat every 30 seconds
        if time.time() - last_output_time > 30:
            safe_print(f"[ingest] ... still running ({int(time.time() - last_output_time)}s since last output)")
            last_output_time = time.time()
        
        # Hard timeout at 30 minutes
        if time.time() - last_output_time > 1800:
            proc.kill()
            raise subprocess.TimeoutExpired([python_exe, wrapper_path], 1800)
        
        time.sleep(0.1)

    # Drain remaining output
    stdout_thread.join(timeout=1)
    stderr_thread.join(timeout=1)
    while True:
        try:
            prefix, line = stdout_queue.get_nowait()
            stdout_lines.append(line)
            safe_print(f"[ingest] {line.rstrip()}")
        except queue.Empty:
            break
    while True:
        try:
            prefix, line = stderr_queue.get_nowait()
            stderr_lines.append(line)
            safe_print(f"[ingest] {line.rstrip()}")
        except queue.Empty:
            break

    exit_code = proc.wait()

finally:
    try:
        os.unlink(wrapper_path)
    except:
        pass

output = {
    "exit_code": exit_code,
    "stdout": "".join(stdout_lines)[-2000:] if stdout_lines else "",
    "stderr": "".join(stderr_lines)[-2000:] if stderr_lines else ""
}
print(json.dumps(output, indent=2))
sys.exit(exit_code)