export default async function handler(event) {
  const { type, action, sessionKey, timestamp, context } = event;

  // Only handle relevant events
  if (type !== "command" && type !== "session") {
    return;
  }

  const validActions = ["new", "reset", "auto-reset"];
  const eventAction = type === "command" ? action : action.replace("auto-", "");
  if (!validActions.includes(eventAction)) {
    return;
  }

  console.log(`[session-ingest] Triggered by ${type}:${action} for session ${sessionKey}`);

  const projectRoot = "C:\\XStudio-AntiGravity";
  const ingestScript = `${projectRoot}\\ingest.py`;

  // Check if ingest.py exists
  const fs = await import("fs");
  if (!fs.existsSync(ingestScript)) {
    console.log(`[session-ingest] ingest.py not found at ${ingestScript}, skipping`);
    return;
  }

  try {
    // Run ingest.py using Python
    const { spawn } = await import("child_process");
    
    const pythonCmd = process.platform === "win32"
  ? "C:\\XStudio-AntiGravity\\python_embed\\python.exe"
  : "python3";
    
    const proc = spawn(pythonCmd, ["ingest.py"], {
      cwd: projectRoot,
      stdio: ["ignore", "pipe", "pipe"],
      env: { ...process.env, PYTHONIOENCODING: "utf-8" }
    });

    let stdout = "";
    let stderr = "";

    proc.stdout.on("data", (data) => {
      stdout += data.toString();
    });

    proc.stderr.on("data", (data) => {
      stderr += data.toString();
    });

    // Wait for completion with timeout
    const exitCode = await new Promise((resolve, reject) => {
      const timeout = setTimeout(() => {
        proc.kill("SIGKILL");
        reject(new Error("Ingestion timed out after 5 minutes"));
      }, 5 * 60 * 1000);

      proc.on("close", (code) => {
        clearTimeout(timeout);
        resolve(code);
      });

      proc.on("error", (err) => {
        clearTimeout(timeout);
        reject(err);
      });
    });

    if (exitCode === 0) {
      console.log(`[session-ingest] Ingestion completed successfully`);
      if (stdout.trim()) {
        console.log(`[session-ingest] stdout: ${stdout.trim()}`);
      }
    } else {
      console.error(`[session-ingest] Ingestion failed with exit code ${exitCode}`);
      if (stderr.trim()) {
        console.error(`[session-ingest] stderr: ${stderr.trim()}`);
      }
      if (stdout.trim()) {
        console.log(`[session-ingest] stdout: ${stdout.trim()}`);
      }
    }

  } catch (err) {
    console.error(`[session-ingest] Error running ingest.py: ${err.message}`);
  }
}