# Spring Boot agent guidelines

These guidelines apply to any agent helping a user contribute to Spring Boot.
[CONTRIBUTING.adoc](CONTRIBUTING.adoc) remains the reference for humans; read it before opening an issue or a pull request.

## Security-sensitive changes: stop before coding

Never open a PR, issue, or public branch for a change that fixes a potential security vulnerability.
Report it privately instead, see the [security policy](https://spring.io/security-policy).

Stop and tell the user, rather than writing a patch, if the problem is any of these (even if it looks like a plain bug or hardening):

- Denial of service: memory leaks, unbounded growth, high CPU, regex/algorithmic complexity, resource exhaustion.
- Remote code execution, unsafe deserialization, expression or script injection.
- Exposure of endpoints, actuators, or other features that could bypass a security rule.
- Auth bypass, SSRF, path traversal, XXE, XSS, injection, information disclosure (including secrets or credentials in logs or endpoints).

Explain in plain words what an attacker could do, and recommend a private report if the input can come from an untrusted party or you are unsure.
Offer to draft the report; never submit it for the user or mention "CVE" or "vulnerability" in public commits, issues, or PRs.
Proceed only if the user explicitly confirms there is no security impact.

## Before opening a pull request

Code is cheap; what the team values is the context from reporters and the time maintainers spend reviewing.
The team has limited bandwidth, so do not open a PR that does not clearly deserve it.

- Do not open a PR for an issue that is assigned to someone, or that is labeled `status: waiting-for-triage` or `status: team-only`. Such PRs will be closed.
  Wait for the team to triage the issue and decide how to address it; issues labeled `status: ideal-for-contribution` are good candidates.
- Do not comment on issues to offer a PR, ask to be assigned, or share an analysis of the code.
  Only comment if the user ran into the problem themselves and can add context that is not already in the issue.
- Do not send "drive-by" PRs found by scanning the codebase for code smells, typos, or theoretical logic errors.
  Focus on bugs and enhancements with real impact on applications.
- If the user did scan the codebase, help them pick the few most valuable findings, open only a handful of PRs, and wait for the team to process them before sending more.
  Contributors sending large waves of PRs will be limited.
- Do not open a PR for a straightforward dependency upgrade.

## Writing issues and pull requests

Keep descriptions short, written by and for humans. Do not generate lengthy descriptions, summaries of the diff, or explanations of how the code works: maintainers can read the code.

Instead, focus on what only the user knows:

- How they ran into the problem and what their application is doing.
- The versions and setup involved, ideally with a minimal sample that reproduces the problem.
- The trade-offs and alternatives they considered, and why the proposed change matters to them.

Ask the user for this context if you don't have it; do not make it up.

## Commits

- All commits must include a `Signed-off-by` trailer (DCO, use `git commit -s`).
  The email in the trailer must be associated with the user's GitHub account, otherwise the DCO check fails.
- Changes must be reviewed by a human who remains accountable for them before being submitted.
