// frontend/cypress/e2e/auth.cy.ts
describe('Authentication Flow', () => {
  beforeEach(() => {
    cy.visit('http://localhost:3000/register');
  });

  it('should allow a user to register, login, and logout', () => {
    const username = `testuser_${Date.now()}`;
    const password = 'password123';

    // Register
    cy.get('#username').type(username);
    cy.get('#password').type(password);
    cy.get('select#role').select('USER');
    cy.get('button[type="submit"]').click();
    cy.contains('Registration successful! You can now log in.').should('be.visible');

    // Login
    cy.url().should('include', '/login');
    cy.get('#username').type(username);
    cy.get('#password').type(password);
    cy.get('button[type="submit"]').click();
    cy.url().should('include', '/dashboard');
    cy.contains('My Tickets').should('be.visible');

    // Logout
    cy.get('nav').contains('Logout').click();
    cy.url().should('include', '/login');
    cy.contains('Login').should('be.visible');
  });

  it('should prevent login with incorrect credentials', () => {
    cy.visit('http://localhost:3000/login');
    cy.get('#username').type('nonexistentuser');
    cy.get('#password').type('wrongpassword');
    cy.get('button[type="submit"]').click();
    cy.contains('Invalid username or password').should('be.visible');
    cy.url().should('include', '/login');
  });
});