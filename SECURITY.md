# Security Policy

## Supported Versions

| Version | Supported          |
|---------|--------------------|
| latest  | :white_check_mark: |
| < latest| :x:                |

Only the most recent commit on the default branch receives security updates. Please upgrade before reporting issues against older code.

## Reporting a Vulnerability

**Please do not report security vulnerabilities through public GitHub issues.**

Instead, please report them privately using the repository's **GitHub Security Advisories** feature: go to the repository's Security tab → "Report a vulnerability" → fill in the form. This sends a private message to the maintainers without disclosing details publicly.

Include as much of the following as you can:

- A clear description of the issue and the impact you believe it has
- Steps to reproduce, including any code, configuration, or commands involved
- Affected versions / commit SHAs
- Your name / handle if you'd like to be credited in the fix release notes
- Whether you intend to disclose publicly, and on what timeline (we will respect a reasonable coordinated disclosure window)

We will acknowledge receipt within **72 hours** and aim to provide a fix or mitigation plan within **14 days** for critical issues and **30 days** for lower-severity issues, depending on complexity.

> This project is in very early development with a small audience. A dedicated security contact channel beyond GitHub Security Advisories is not currently provided. If GitHub Advisories are unavailable for some reason, please open a public issue and it will be triaged — but expect a slower response.

## Scope

The following are in scope:

- Authentication / authorization bypass
- Credential storage / transmission issues (we store API keys locally; please flag any weakness)
- Code execution from untrusted data (e.g. malformed SSE payloads, Markdown rendering XSS, deep-link handling)
- Dependency vulnerabilities with a plausible exploit path against the app
- Privacy / data leakage (e.g. logs containing user content, unintended network egress)

The following are generally **out of scope**:

- Issues that require the user to have a rooted device with arbitrary code execution
- Denial of service against a service the user controls (your own Hermes server)
- Theoretical vulnerabilities without a concrete attack scenario
- "Best practice" suggestions without a demonstrated impact

## Safe Harbor

We will not pursue legal action against researchers who:

- Make a good-faith effort to avoid privacy violations, data destruction, or service disruption
- Only interact with accounts they own or have explicit permission to access
- Stop testing immediately and report privately if they encounter user data they did not expect to see
- Give us a reasonable opportunity to fix the issue before any public disclosure

## Recognition

We are happy to credit reporters in the fix release notes unless they prefer to remain anonymous.

## Past Advisories

None published yet.
