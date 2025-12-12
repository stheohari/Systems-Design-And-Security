import { test, expect } from '@playwright/test';

test('user cannot login with incorrect credentials', async ({ page }) => {
  await page.goto('http://localhost:5173/');

  await expect(page.getByRole('heading', { name: 'Login' })).toBeVisible();

  await page.fill('input[id="username"]', 'wronguser@sheffield.ac.uk');
  await page.fill('input[id="password"]', 'WrongPassword123!');

  await page.click('button[type="submit"]');

  await expect(page.getByText('Login failed. Please check your username and password and try again.')).toBeVisible();
});

test('user cannot login with empty credentials', async ({ page }) => {
  await page.goto('http://localhost:5173/');

  await page.click('button[type="submit"]');

  await expect(page.getByRole('heading', { name: 'Login' })).toBeVisible();
});

test('user cannot login with wrong password', async ({ page }) => {
  await page.goto('http://localhost:5173/');

  await page.fill('input[id="username"]', 'c@sheffield.ac.uk');
  await page.fill('input[id="password"]', 'WrongPassword!');

  await page.click('button[type="submit"]');

  await expect(page.getByText('Login failed. Please check your username and password and try again.')).toBeVisible();
});
