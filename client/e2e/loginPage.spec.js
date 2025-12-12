import { test, expect } from '@playwright/test';

test('login page displays correctly', async ({ page }) => {
  await page.goto('http://localhost:5173/');

  await expect(page.getByRole('heading', { name: 'Login' })).toBeVisible();
  await expect(page.locator('input[id="username"]')).toBeVisible();
  await expect(page.locator('input[id="password"]')).toBeVisible();
  await expect(page.getByRole('button', { name: 'Submit' })).toBeVisible();
});

test('login page has signup link', async ({ page }) => {
  await page.goto('http://localhost:5173/');

  await expect(page.getByText("Don't have an account yet?")).toBeVisible();
  await expect(page.getByRole('link', { name: 'here' })).toBeVisible();
});

test('navbar is visible on login page', async ({ page }) => {
  await page.goto('http://localhost:5173/');

  await expect(page.getByText('Assessment Progress Tracker')).toBeVisible();
  await expect(page.getByText('Options')).toBeVisible();
});

test('can navigate to help page without login', async ({ page }) => {
  await page.goto('http://localhost:5173/help');

  await expect(page.getByRole('heading', { name: 'Help', exact: true })).toBeVisible();
});

test('can navigate to about us page without login', async ({ page }) => {
  await page.goto('http://localhost:5173/about-us');

  await expect(page.getByRole('heading', { name: 'About Us' })).toBeVisible();
});
