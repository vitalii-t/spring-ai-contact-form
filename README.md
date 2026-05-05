# Spring AI Contact Form

Spring Boot 3.4 application with a contact form at `/contact`, Anthropic-based classification, smart team routing, and Mailtrap email delivery.

## Features

- Server-side validation for all required contact fields
- AI classification into `sales`, `support`, `partnership`, `spam`, or `other`
- Urgency detection: `high`, `normal`, or `low`
- Smart routing to the correct team email for non-spam submissions
- Mailtrap tagging on every outgoing email with the `X-MT-Category` header
- Spam submissions are logged and do not trigger notification or auto-reply emails
- Auto-reply email for every non-spam submitter
- Graceful degradation when Anthropic fails: fallback classification is `other`
- Isolated email sends so one failure does not block the other send

## Requirements

- Java 21
- An Anthropic API key
- A Mailtrap API token

## Setup

1. Export the required environment variables.

```powershell
$env:ANTHROPIC_API_KEY="ant-api-key"
$env:MAILTRAP_API_TOKEN="mailtrap-token"
$env:MAIL_FROM_ADDRESS="hello@yourdomain.com"
$env:MAIL_FROM_NAME="Acme Contact Desk"

$env:ROUTE_SALES_EMAIL="sales@yourdomain.com"
$env:ROUTE_SUPPORT_EMAIL="support@yourdomain.com"
$env:ROUTE_PARTNERSHIP_EMAIL="partnerships@yourdomain.com"
$env:ROUTE_DEFAULT_EMAIL="info@yourdomain.com"
```

2. Optional: switch Mailtrap to sandbox inbox delivery instead of production sending.

```powershell
$env:MAILTRAP_SANDBOX="true"
$env:MAILTRAP_INBOX_ID="1234567"
```

3. Optional: override the Anthropic model alias.

```powershell
$env:CONTACT_AI_MODEL="claude-3-5-sonnet-latest"
```

4. Start the app.

```powershell
.\gradlew.bat bootRun
```

5. Open `http://localhost:8080/contact`.

## Usage Notes

- Required fields: `name`, `email`, `subject`, `message`
- Validation failures redisplay the form and show field errors
- Non-spam submissions:
  - are classified by Anthropic
  - send one notification email to the routed team mailbox
  - send one auto-reply email back to the submitter
- Spam submissions are only logged
- Notification emails use the AI category as `X-MT-Category`
- Auto-replies use `X-MT-Category: auto-reply`

## Example Messages

- `How much does the enterprise plan cost for 200 users?`
  Expected: `sales`
- `Our users are seeing a 500 error when logging in.`
  Expected: `support`, usually `high`
- `We want to integrate your API into our platform.`
  Expected: `partnership`
- `Buy cheap watches now!!!`
  Expected: `spam`
- `Your documentation is excellent.`
  Expected: `other`

## Testing

Run the minimal integration tests with:

```powershell
.\gradlew.bat test
```

The test suite covers two real submission paths:

- non-spam submission routes to the correct team and sends the auto-reply
- spam submission sends no emails
