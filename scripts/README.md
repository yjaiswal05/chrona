This folder contains helper scripts to upload the local `demo-data` files into a Cognee Cloud dataset.

PowerShell (Windows):

1. Set environment variables in the same shell/session:

```powershell
$env:COGNEE_ENDPOINT = "https://your-tenant.aws.cognee.ai"
$env:COGNEE_API_KEY = "YOUR_API_KEY"
```

2. Run the script from the repo root or the `scripts` folder:

```powershell
cd "c:\Users\Asus\Desktop\codex project\chrona\scripts"
.\upload_demo_to_cognee.ps1
```

Bash (Linux/macOS):

```bash
COGNEE_ENDPOINT="https://your-tenant.aws.cognee.ai" COGNEE_API_KEY="YOUR_API_KEY" ./scripts/upload_demo_to_cognee.sh
```

Notes:
- The scripts create a dataset named `chrona-demo-<timestamp>` by default.
- They POST each file in `demo-data` to `/api/v1/remember` and then trigger `/api/v1/cognify`.
- Do not paste secrets into chat; set them in your local environment before running.
