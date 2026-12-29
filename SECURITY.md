# Security Policy

## Reporting a vulnerability

Please do not report exploitable vulnerabilities in public issues or discussions. Use GitHub's private vulnerability reporting feature for this repository if it is enabled. If private reporting is unavailable, contact the repository maintainer privately through a verified contact method.

Include the affected version or commit, impact, reproduction steps, and a proposed mitigation when possible. Do not include real API keys, passwords, personal data, or other secrets in a report.

## Supported versions

Security fixes are currently developed on the active development branch. Releases and supported-version commitments will be documented when stable releases are published.

## Secret handling

- Never commit API keys, signing keys, passwords, access tokens, or production credentials.
- Store Jarvis API keys only through the in-app secure settings flow.
- Revoke and rotate any credential that may have been exposed, even if the commit is later reverted.
- Do not attach unredacted logs or configuration exports containing credentials.

## Scope and safe testing

Only test systems and networks you own or have explicit permission to assess. Do not attempt denial of service, credential theft, or unauthorised access.
