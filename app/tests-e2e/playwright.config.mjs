import { defineConfig } from '@playwright/test';

const jsonOutput = process.env.PLAYWRIGHT_JSON_OUTPUT || 'playwright-report/results.json';

export default defineConfig({
  testDir: './tests',
  fullyParallel: false,
  workers: 1,
  retries: 0,
  reporter: [['list'], ['html', { open: 'never' }], ['json', { outputFile: jsonOutput }]],
  use: {
    baseURL: process.env.BASE_URL || 'http://127.0.0.1:8089',
    viewport: { width: 1280, height: 800 },
    headless: true,
    launchOptions: {
      executablePath: process.env.CHROMIUM_PATH || '/usr/sbin/chromium',
    },
  },
});
