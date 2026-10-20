const { spawnSync } = require('node:child_process');
const { resolve } = require('node:path');

// Use process.cwd() as the working directory
const APP_ROOT = process.cwd();

const result = spawnSync('node', ['scripts/run-tests.mjs', '--all'], {
  cwd: APP_ROOT,
  stdio: 'inherit',
  encoding: 'utf-8',
  timeout: 300000
});

if (result.error) {
  console.error('Test runner failed to start:', result.error);
  return { notify: `Test runner failed: ${result.error.message}` };
}

if (result.status !== 0) {
  return { notify: `Tests failed with exit code ${result.status}` };
}

return { notify: 'All tests passed!' };