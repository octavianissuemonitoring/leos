import { expect as baseExpect } from '@playwright/test';
import { setDefaultTimeout } from '@cucumber/cucumber';

// Configure Playwright assertion timeout
export const expect = baseExpect.configure({
    timeout: 30000
});

// Configure Cucumber step timeout
setDefaultTimeout(30000);