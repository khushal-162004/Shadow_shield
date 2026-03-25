# ⚡ Quick Reference: Upload to GitHub in 5 Minutes

## Copy & Paste Commands

### **Step 1: Open PowerShell**
```powershell
cd C:\Shadow_shield
```

### **Step 2: Create GitHub Repo**
- Go to https://github.com/new
- Name: `Shadow_shield`
- Select: Public
- Leave Initialize unchecked
- Click Create

### **Step 3: Run These Commands** (Replace YOUR_USERNAME)

```powershell
git remote add origin https://github.com/YOUR_USERNAME/Shadow_shield.git
git branch -M main
git push -u origin main
```

### **Step 4: Enter Credentials**
- Username: Your GitHub username
- Password: Your Personal Access Token (NOT your password!)

---

## Get Personal Access Token in 30 Seconds

1. Go to GitHub.com → Click your avatar (top right) → Settings
2. Scroll down → **Developer settings** → **Personal access tokens** → **Tokens (classic)**
3. Click **Generate new token**
4. Name: `Shadow_shield`
5. Check: `repo` (full control of repositories)
6. Scroll down → **Generate token**
7. **Copy the token** (save it!)
8. Use this as your password in Step 3

---

## Verify Upload

Visit: `https://github.com/YOUR_USERNAME/Shadow_shield`

You should see:
- ✅ All files from your project
- ✅ README.md displayed nicely
- ✅ Commit history

---

## That's It! 🎉

Your project is now:
- Backed up on GitHub
- Shareable with others
- Ready for collaboration
- Visible to the world (if public)

**Share this link:** `https://github.com/YOUR_USERNAME/Shadow_shield`

---

## Troubleshooting Quick Fixes

| Problem | Solution |
|---------|----------|
| "Origin already exists" | `git remote remove origin` then try again |
| "Permission denied" | Check you're using Personal Access Token, not password |
| "Error authenticating" | Copy token without extra spaces |
| Files don't show | Refresh page, check push succeeded |

---

## Push More Code Later

After initial setup, pushing updates is easy:

```powershell
cd C:\Shadow_shield
git add .
git commit -m "Your change description"
git push origin main
```

---

**Need help? See detailed guide in GITHUB_UPLOAD_GUIDE.md**

