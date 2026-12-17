# Tomorrow's project demonstration

1. Install MobileShield.apk on an Android 10+ phone and launch it.
2. Tap **Run full device scan** and explain the assessed security score, warning count and unknown count.
3. Open **Audit** and show screen lock, patch freshness, encryption, network and root indicators. Unknown is intentionally not a pass.
4. Open **Apps** > filter user apps > review any app. Explain requested vs granted permissions, rule-based priority and the separate educational ML triage.
5. Open **Privacy** and inspect camera/microphone/location grant inventory.
6. Change a permission of a test app through Android settings (with user consent); return to MobileShield and run another scan. Compare snapshots in Privacy.
7. Open **Tools** and analyze an example HTTPS URL. Try http://127.0.0.1 to demonstrate local pattern warnings; the app does not visit it. Import a QR image and inspect its decoded contents.
8. Open **Reports** > Export PDF. Review the saved file in your PDF viewer.
9. Enable periodic audits in Settings. Explain that Android controls when jobs run.
10. Explain the honest limitations, local storage and no root escalation. A normal Android app cannot monitor all other apps' real-time camera/mic use or traffic directly.

## Viva answers
- Why no backend? Reduced privacy exposure, storage and deployment complexity. Input for the optional threat lookup is sent only after consent.
- Why native Java? Supports standard Android APIs with minimal runtime dependencies; small package and shorter build time.
- Is a high-risk app malware? No. The review priority identifies indicators that need context; it is not a malware verdict.
- What is the AI? A tiny logistic model trained on illustrative examples, used as an experimental triage demonstration only, plus optional redacted prompt sharing. It is not a validated malware classifier.
- Does the app require root? No; it checks partial root indicators without acquiring privileges.

## Theme demonstration (v1.1)
Open the app in Threat Ops dark mode, tap **Light** in the top-right corner, and demonstrate the warm light theme. Return to dark mode via the header or **Settings > Appearance**. The appearance setting is saved separately from security scan history. Demonstrate the actual score, passed/review/unknown counts and category cards; no score is simulated on a fresh install.
