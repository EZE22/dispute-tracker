# Intent: Dispute Tracker

## What we are building
A web app where bank support agents log, track and resolve card transaction disputes. A support agent opens a dispute against a transaction, moves it through clear statuses, and sees its full history. AI helps in two ways: a workflow suggests a category and summary, and an AI agent investigates a dispute and recommends an outcome. A human makes every decision.

## Why
Our made up customer, Harbor Point Credit Union, tracks disputes in spreadsheets and email. Cases get lost, deadlines are missed, and nobody can tell how long a dispute has been open. Card network rules give a bank a fixed window to respond, so a missed deadline costs real money.

## Who it is for
- Primary user: support agents who handle disputes day to day.
- Secondary user: a support team lead who needs to see open cases, aging and upcoming deadlines.
- Reviewer: the customer's engineering team, who must be able to run, test and support it.

## Status rules
- Open can move to Under Review or Rejected.
- Under Review can move to Resolved, Rejected, or back to Open when the support agent needs more information from the customer.
- Resolved and Rejected are final. They cannot reopen.

## What done looks like
1. A support agent can create a dispute for a transaction, change its status, and add notes, through the React UI.
2. Transactions are synthetic records seeded into PostgreSQL. A dispute references an existing transaction.
3. Status changes follow the status rules above only, enforced in the backend.
4. Each dispute has a response due date set from its open date. The team lead sees open disputes sorted by days remaining, with overdue disputes flagged.
5. Every dispute keeps an audit history of who changed what and when. Until login exists, every change records a placeholder user ID.
6. Each status change publishes an event to Kafka. A separate consumer records it, standing in for downstream systems such as customer notifications and reporting, so they can react without calling the API.
7. An AI intake workflow runs a prompt chain on the customer's description: extract key facts, then suggest a category, then write a short summary. Code validates each step's output before the next step runs, with a timeout, limited retry and a safe fallback. Its output feeds the investigation agent.
8. An AI investigation agent runs a bounded tool loop on a dispute. It chooses read only tools (transaction lookup, customer history, merchant dispute history, similar past disputes), reads the results, and returns a recommendation with its reasoning and evidence. It has a step limit, a tool allowlist, a logged trace of every step, and an evaluation set of disputes with known outcomes. It cannot change a dispute. The support agent accepts or rejects the recommendation.
9. All models run locally through Ollama, so no customer text leaves the machine.
10. With Ollama stopped, both AI features fall back safely and the rest of the app works normally.
11. The whole system starts with one Docker Compose command, with health checks.
12. CI runs lint, format check, static analysis, tests with a coverage floor, and a vulnerability scan on every pull request.
13. A README, CHANGELOG and decision notes let a stranger set up, run and test it in under 15 minutes.

## Out of scope
- Real customer data. All data is synthetic.
- Real card network or core banking integrations. These are faked behind an interface.
- Login, roles and permissions. A placeholder user stands in, and real login is a possible later phase.
- An AI agent that changes disputes on its own. The AI agent only recommends; a human decides.
- Cloud deployment. Local Docker Compose only.
- Mobile app and customer self service portal.