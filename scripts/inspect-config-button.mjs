#!/usr/bin/env node
/**
 * Inspect the config page Confirm button - check if disabled and why.
 * Run with: npx playwright run scripts/inspect-config-button.mjs
 * Or: node --experimental-strip-types scripts/inspect-config-button.mjs (if playwright in path)
 * Requires: app running at http://localhost:8080
 */
const { chromium } = await import('../ui/node_modules/playwright/index.mjs');

const BASE = process.env.BASE_URL || 'http://localhost:8080';

async function main() {
  const browser = await chromium.launch({ headless: true });
  const page = await browser.newPage();

  try {
    // Hash routing: config is at /#/config
    await page.goto(`${BASE}/#/config`, { waitUntil: 'networkidle' });

    // Wait for Angular to render - config loads async
    await page.waitForSelector('form', { timeout: 5000 });
    await page.waitForTimeout(2000); // allow config fetch to complete

    const btn = await page.locator('button[type="submit"]').first();
    const count = await btn.count();
    console.log('Submit buttons found:', count);

    if (count === 0) {
      console.log('No submit button found. Page HTML:', await page.content());
      return;
    }

    const disabled = await btn.getAttribute('disabled');
    const ariaDisabled = await btn.getAttribute('aria-disabled');
    const classes = await btn.getAttribute('class');
    const html = await btn.innerHTML();
    const isVisible = await btn.isVisible();

    console.log('Confirm button:');
    console.log('  disabled attr:', disabled);
    console.log('  aria-disabled:', ariaDisabled);
    console.log('  classes:', classes);
    console.log('  visible:', isVisible);
    console.log('  text:', (await btn.textContent()).trim());

    // Check form state
    const form = page.locator('form');
    const formDisabled = await form.getAttribute('disabled');
    const formClass = await form.getAttribute('class');
    console.log('Form disabled:', formDisabled, 'class:', formClass);

    // Check formGroup validity via Angular (we can't easily, but we can try clicking)
    const clickable = await btn.isEnabled().catch(() => false);
    console.log('Button isEnabled():', clickable);

    // Try clicking
    await btn.click();
    await page.waitForTimeout(1000);
    const url = page.url();
    console.log('After click, URL:', url);
    const toast = await page.locator('.toast-message, .toast-success, [role="alert"]').first();
    const toastCount = await toast.count();
    console.log('Toast/alert after click:', toastCount > 0 ? await toast.textContent() : 'none');
  } catch (err) {
    console.error('Error:', err.message);
  } finally {
    await browser.close();
  }
}

main();
