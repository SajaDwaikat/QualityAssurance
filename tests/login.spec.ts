import { test, expect } from '@playwright/test';
import { LoginPage } from '../pages/login.page';

test.describe('SauceDemo Login Page Tests (POM)', () => {

  test('Verify login page loads correctly', async ({ page }) => {
    const loginPage = new LoginPage(page);

    await loginPage.goto();
    await loginPage.verifyLoginPageElements();
  });

 
  test('Valid login with standard_user', async ({ page }) => {
    const loginPage = new LoginPage(page);

    await loginPage.goto();
    await loginPage.login('standard_user', 'secret_sauce');

    await expect(page).toHaveURL(/inventory\.html/);
    await expect(page.locator('.title')).toHaveText('Products');
  });

 
  test('Invalid login - wrong password', async ({ page }) => {
    const loginPage = new LoginPage(page);

    await loginPage.goto();
    await loginPage.login('standard_user', 'wrong_password');

    await loginPage.verifyErrorMessage(
      'Username and password do not match'
    );
  });


  test('Invalid login - wrong username', async ({ page }) => {
    const loginPage = new LoginPage(page);

    await loginPage.goto();
    await loginPage.login('wrong_user', 'secret_sauce');

    await loginPage.verifyErrorMessage(
      'Username and password do not match'
    );
  });

  
  test('Login with empty username and password', async ({ page }) => {
    const loginPage = new LoginPage(page);

    await loginPage.goto();
    await loginPage.login('', '');

    await loginPage.verifyErrorMessage('Username is required');
  });

 
  test('Login with empty password only', async ({ page }) => {
    const loginPage = new LoginPage(page);

    await loginPage.goto();
    await loginPage.login('standard_user', '');

    await loginPage.verifyErrorMessage('Password is required');
  });


  test('Login with locked out user', async ({ page }) => {
    const loginPage = new LoginPage(page);

    await loginPage.goto();
    await loginPage.login('locked_out_user', 'secret_sauce');

    await loginPage.verifyErrorMessage(
      'Sorry, this user has been locked out'
    );
  });
});
