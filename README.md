# Contact Us — Faculdade Horizonte

Contact page for a fictional college, with a Frontend in **plain HTML, CSS and JavaScript** (no frameworks) and a Backend in **Java with Spring Boot and MySQL**. The project started as a Frontend exercise to practice semantic markup, responsive styling and basic interactivity.

🔗 **Live demo:** https://marllonlran.github.io/college-contact-form/

> GitHub Pages serves the Frontend; the API and MySQL are hosted on Railway.

## Features

- Form split into two sections: **About you** and **Your message**
- Native browser validation (required fields, email format and minimum length)
- Error messages shown only after the user interacts with a field, linked to it through `aria-describedby` for screen readers
- Role selector styled as chips (Prospective student, Current student and so on)
- Real-time character counter on the message field
- Automatic phone mask in the Brazilian format: `(00) 00000-0000`
- Submit button changes to "Sending…" to prevent duplicate submissions
- Messages stored in MySQL through a REST API, with server-side validation as well
- Submission errors shown on the page itself, without losing what was typed
- Admin page with login to read and manage messages
- Thank-you page that greets the user by name
- Responsive layout that works well on mobile devices
- Automatic dark mode that follows the system theme
- Respects the "reduce motion" accessibility setting

## Technologies

| Technology | Usage |
| --- | --- |
| HTML5 | Semantic structure and form validation |
| CSS3 | Custom properties, Grid, Flexbox, `clamp()`, media queries and pseudo-classes |
| JavaScript | Event handling, DOM manipulation, `fetch` and `sessionStorage` |
| Google Fonts | Fraunces (headings) and Inter (body text) |
| Java 25 and Spring Boot 4.2 | REST API (Web MVC, Validation, Data JPA and Security) |
| MySQL | Application database |
| H2, JUnit and MockMvc | Automated tests with an in-memory database |
| Docker and Railway | Backend packaging and hosting |

## Project structure

```
.
├── index.html        # Contact form page
├── thank-you.html    # Page shown after submission
├── css/
│   └── styles.css    # All styles
├── js/
│   └── main.js       # Counter, phone mask, API address and submission
└── backend/          # Spring Boot API
    └── src/
        ├── main/java/br/com/horizonte/contact/
        │   ├── config/      # CORS, login and security
        │   ├── controller/  # Endpoints and error handling
        │   ├── dto/         # API input and output data
        │   ├── model/       # Contact entity
        │   └── repository/  # Database access
        ├── main/resources/static/admin/  # Admin screens
        └── test/            # Tests with H2
```

## Getting started

### Requirements

- JDK 25
- MySQL 8.4 (no need to install Maven: the project uses the Maven Wrapper)
- A local server for the Frontend, such as the **Live Server** extension for VS Code

### 1. Clone the repository

```bash
git clone https://github.com/marllonlran/college-contact-form.git
```

### 2. Create the database

In MySQL, connected as `root`, create the database and a dedicated user for the application, replacing the sample password:

```sql
CREATE DATABASE college_contact CHARACTER SET utf8mb4;
CREATE USER 'contact_app'@'localhost' IDENTIFIED BY 'change-this-password';
GRANT ALL PRIVILEGES ON college_contact.* TO 'contact_app'@'localhost';
```

The `contacts` table is created automatically when the Backend starts.

### 3. Run the Backend

In PowerShell:

```powershell
cd backend
$env:DB_PASSWORD = "the-password-you-created"
$env:ADMIN_PASSWORD = "another-password-with-12-or-more-characters"
.\mvnw.cmd spring-boot:run
```

To check that it is running, open http://localhost:8080/api/ping.

> `Access denied` in the log means that `DB_PASSWORD` is wrong or was not set in that terminal. `Communications link failure` means that MySQL is not running.

### 4. Open the Frontend

Open `index.html` with **Live Server** (port 5500). Double-clicking the file won't work for submissions, because CORS only allows the configured addresses.

### Tests

The tests use in-memory H2, so they need neither MySQL nor environment variables:

```powershell
cd backend
.\mvnw.cmd test
```

## Environment variables

| Variable | Description | Required | Default value |
| --- | --- | --- | --- |
| `DB_PASSWORD` | Database password | Yes | — |
| `ADMIN_PASSWORD` | Admin password (at least 12 characters) | Yes | — |
| `ADMIN_USERNAME` | Admin username | No | `admin` |
| `DB_USERNAME` | Database username | No | `contact_app` |
| `DB_URL` | Database address | No | `jdbc:mysql://localhost:3306/college_contact` |
| `CORS_ORIGINS` | Allowed origins | No | `http://localhost:5500,http://127.0.0.1:5500,https://marllonlran.github.io` |
| `PORT` | API port | No | `8080` |

In the Frontend, the address of the published API is set in the `PRODUCTION_API_URL` constant at the top of `js/main.js`. On `localhost`, the form always uses `http://localhost:8080`.

### Deployment

Every push to `main` is deployed automatically: GitHub Pages publishes the Frontend, and Railway builds the API from the `backend` folder using its `Dockerfile`.

## Admin page

At `/admin`, on the Backend address, the administrator can read, reply to, mark as read and delete messages.

- Login with Spring Security and a password set only through an environment variable
- 15-minute lockout after 5 wrong passwords from the same address
- CSRF protection and a Content Security Policy (CSP) against injected scripts
- CORS allowed only for form submissions; unknown routes are denied

## Endpoints

| Method | Route | Description | Responses |
| --- | --- | --- | --- |
| `GET` | `/api/ping` | Checks whether the API is up | `200` |
| `POST` | `/api/contacts` | Validates and saves a contact | `201` or `400` |
| `GET` | `/api/admin/contacts` | Lists contacts 🔒 | `200` or `401` |
| `PATCH` | `/api/admin/contacts/{id}` | Marks as read or unread 🔒 | `200`, `400`, `401`, `403` or `404` |
| `DELETE` | `/api/admin/contacts/{id}` | Deletes a contact 🔒 | `204`, `401`, `403` or `404` |

🔒 Requires admin login.

Sample body for `POST /api/contacts` (only `phone` is optional):

```json
{
  "firstName": "Ana",
  "lastName": "Silva",
  "email": "ana@example.com",
  "phone": "(83) 98888-7777",
  "role": "current-student",
  "department": "registrar",
  "subject": "Academic transcript",
  "message": "I would like to request my academic transcript.",
  "consent": true
}
```

- `role`: `prospective-student`, `current-student`, `parent-guardian` or `alumnus`
- `department`: `admissions`, `tuition`, `registrar`, `internships-careers`, `it-support` or `other`

`201` response:

```json
{ "id": 1, "message": "Contact saved successfully." }
```

`400` response:

```json
{
  "message": "Please check the form fields.",
  "errors": { "email": "Please enter a valid email address." }
}
```

## What I learned

### HTML

- I structured the form with **semantic** tags: `<main>`, `<form>`, `<fieldset>` and `<legend>` to group related fields.
- I linked each `<label>` to its field with `for` and `id`, which improves accessibility and lets users click the label to focus the field.
- I grouped the role chips in their own `<fieldset>` with a `<legend>`, the native way to label a group of radio buttons.
- I linked each error message to its field with `aria-describedby`, so screen readers announce it.
- I used the right input types (`email`, `tel`, `radio`, `checkbox`) and attributes such as `required`, `minlength`, `maxlength` and `autocomplete`, so the browser itself validates the data and helps the user.
- I understood the difference between using `<br>` for spacing and leaving spacing to CSS.

### CSS

- I organized colors and sizes in **custom properties** (`:root`), so the theme can be changed by editing a few values.
- I implemented **dark mode** with `prefers-color-scheme`, redefining only those variables, and disabled transitions with `prefers-reduced-motion`.
- I used `:is()` to apply one rule to several selectors and `clamp()` for a heading that adapts to the screen size.
- I used **Grid** to place fields side by side and **Flexbox** to align labels, chips and the checkbox.
- I made the layout **responsive** with `@media`: on mobile, fields stack in a single column and the button takes the full width.
- I styled the interaction states: `:hover`, `:focus-visible`, `:checked` and `:user-invalid`.
- I turned radio buttons into chips by visually hiding the input and styling the adjacent `<span>` with the `+` combinator.
- **A bug that taught me a lot:** I forgot a `;` and a `}` in one rule, and all the CSS below it stopped working. I learned to check that braces are closed correctly and to pay attention to editor warnings.

### JavaScript

- I split the script into small functions with clear names (`formatPhone`, `saveName`, `retrieveName`, `setUpForm`, `setUpThankYouPage`), each with a single responsibility.
- I selected elements with `getElementById` and `form.elements` and handled user actions with `addEventListener`.
- I created a **character counter** updated on the `input` event.
- I created a **phone mask** using a regular expression (`/\D/g`) to keep only the digits before formatting them.
- On submit, I call `event.preventDefault()`, disable the button and send the data to the API with `fetch`. Only after the contact is saved does the name go to `sessionStorage` and the page redirect to the form's `action`.
- I used `try/catch` so the page keeps working even if the browser blocks storage.
- I learned to use **a single JS file on two pages**, checking that each element exists before using it.

## Next steps

- [x] Send the data to a Java Backend with Spring Boot and MySQL
- [x] Host the Backend so submissions work on the published site
- [x] Add dark mode with `prefers-color-scheme`
- [x] Link error messages to fields with `aria-describedby`
- [x] Put the chip group in its own `<fieldset>`
- [ ] Add a button to switch manually between light and dark themes

## Author

Developed by **Marllon Lorran** — [LinkedIn](https://www.linkedin.com/in/marllonlran/) · [GitHub](https://github.com/marllonlran)
