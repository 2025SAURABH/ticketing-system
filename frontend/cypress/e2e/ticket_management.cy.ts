// frontend/cypress/e2e/ticket_management.cy.ts
describe('Ticket Management Flow', () => {
  let adminUsername;
  let adminPassword;
  let userUsername;
  let userPassword;
  let supportAgentUsername;
  let supportAgentPassword;

  before(() => {
    // Register an admin user
    cy.visit('http://localhost:3000/register');
    adminUsername = `admin_${Date.now()}`;
    adminPassword = 'adminpassword';
    cy.get('#username').type(adminUsername);
    cy.get('#password').type(adminPassword);
    cy.get('select#role').select('ADMIN');
    cy.get('button[type="submit"]').click();
    cy.contains('Registration successful!').should('be.visible');

    // Register a regular user
    cy.visit('http://localhost:3000/register');
    userUsername = `user_${Date.now()}`;
    userPassword = 'userpassword';
    cy.get('#username').type(userUsername);
    cy.get('#password').type(userPassword);
    cy.get('select#role').select('USER');
    cy.get('button[type="submit"]').click();
    cy.contains('Registration successful!').should('be.visible');

    // Register a support agent
    cy.visit('http://localhost:3000/register');
    supportAgentUsername = `agent_${Date.now()}`;
    supportAgentPassword = 'agentpassword';
    cy.get('#username').type(supportAgentUsername);
    cy.get('#password').type(supportAgentPassword);
    cy.get('select#role').select('SUPPORT_AGENT');
    cy.get('button[type="submit"]').click();
    cy.contains('Registration successful!').should('be.visible');
  });

  beforeEach(() => {
    // Login as the regular user for most tests
    cy.visit('http://localhost:3000/login');
    cy.get('#username').type(userUsername);
    cy.get('#password').type(userPassword);
    cy.get('button[type="submit"]').click();
    cy.url().should('include', '/dashboard');
  });

  afterEach(() => {
    // Logout after each test
    cy.get('nav').contains('Logout').click();
    cy.url().should('include', '/login');
  });

  it('should allow a user to create and view their own ticket', () => {
    const ticketSubject = `User Ticket ${Date.now()}`;
    const ticketDescription = 'This is a test ticket created by a regular user.';

    // Create ticket
    cy.contains('Create New Ticket').click();
    cy.url().should('include', '/dashboard/create-ticket');
    cy.get('#subject').type(ticketSubject);
    cy.get('#description').type(ticketDescription);
    cy.get('select#priority').select('HIGH');
    cy.get('button[type="submit"]').click();
    cy.contains('Ticket created successfully!').should('be.visible');
    cy.url().should('include', '/dashboard');

    // Verify ticket is visible in dashboard
    cy.contains(ticketSubject).should('be.visible');
    cy.contains('HIGH').should('be.visible');
    cy.contains('Open').should('be.visible');

    // View ticket details
    cy.contains(ticketSubject).parent('tr').find('a').contains('View').click();
    cy.url().should('include', '/dashboard/tickets/');
    cy.contains(ticketSubject).should('be.visible');
    cy.contains(ticketDescription).should('be.visible');
    cy.contains('Priority: HIGH').should('be.visible');
    cy.contains('Status: Open').should('be.visible');
  });

  it('should allow a user to add a comment to their own ticket', () => {
    const ticketSubject = `Comment Test Ticket ${Date.now()}`;
    const ticketDescription = 'This ticket is for testing comments.';
    const commentContent = 'This is the first comment.';

    // Create ticket
    cy.contains('Create New Ticket').click();
    cy.get('#subject').type(ticketSubject);
    cy.get('#description').type(ticketDescription);
    cy.get('button[type="submit"]').click();
    cy.contains('Ticket created successfully!').should('be.visible');

    // View ticket details
    cy.contains(ticketSubject).parent('tr').find('a').contains('View').click();
    cy.url().should('include', '/dashboard/tickets/');

    // Add comment
    cy.get('textarea[placeholder="Type your comment here..."]').type(commentContent);
    cy.contains('Add Comment').click();
    cy.contains(commentContent).should('be.visible');
    cy.get('textarea[placeholder="Type your comment here..."]').should('have.value', ''); // Check if textarea is cleared
  });

  it('should allow an admin to view all tickets and update status/assignee', () => {
    // Create a ticket as a regular user first
    cy.contains('Create New Ticket').click();
    cy.get('#subject').type(`Admin Test Ticket ${Date.now()}`);
    cy.get('#description').type('This ticket will be managed by admin.');
    cy.get('button[type="submit"]').click();
    cy.contains('Ticket created successfully!').should('be.visible');
    cy.get('nav').contains('Logout').click(); // Logout regular user

    // Login as admin
    cy.visit('http://localhost:3000/login');
    cy.get('#username').type(adminUsername);
    cy.get('#password').type(adminPassword);
    cy.get('button[type="submit"]').click();
    cy.url().should('include', '/dashboard');

    // Navigate to Admin Tickets page
    cy.get('nav').contains('All Tickets').click();
    cy.url().should('include', '/admin/tickets');
    cy.contains('Admin Panel - Ticket Management').should('be.visible');

    // Find the newly created ticket and update its status
    cy.contains('This ticket will be managed by admin.').parents('tr').within(() => {
      cy.get('select').eq(0).select('In Progress'); // Update status
    });
    cy.contains('In Progress').should('be.visible');

    // Assign the ticket to the support agent
    cy.contains('This ticket will be managed by admin.').parents('tr').within(() => {
      cy.get('select').eq(1).select(supportAgentUsername); // Assign to support agent
    });
    cy.contains(supportAgentUsername).should('be.visible');
  });
});