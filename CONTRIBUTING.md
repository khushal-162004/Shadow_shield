# Contributing to Shadow Shield

Thank you for your interest in contributing to Shadow Shield! We welcome contributions from the community.

## Ways to Contribute

- **Report Bugs** - Found an issue? Create a GitHub issue
- **Suggest Features** - Have ideas? Share them in Discussions
- **Improve Documentation** - Help us improve the README and guides
- **Submit Code** - Create pull requests with improvements
- **Testing** - Test the app and report any issues

## Getting Started

### 1. Fork the Repository
Click the "Fork" button on the GitHub page to create your own copy.

### 2. Clone Your Fork
```bash
git clone https://github.com/YOUR_USERNAME/Shadow_shield.git
cd Shadow_shield
```

### 3. Create a Branch
```bash
git checkout -b feature/your-feature-name
# or for bug fixes:
git checkout -b bugfix/bug-description
```

### 4. Make Your Changes
- Keep changes focused and minimal
- Follow Android coding conventions
- Write meaningful commit messages

### 5. Commit Your Changes
```bash
git add .
git commit -m "Brief description of changes"
```

### 6. Push to Your Fork
```bash
git push origin feature/your-feature-name
```

### 7. Create a Pull Request
1. Go to the original repository on GitHub
2. Click "Pull requests" → "New pull request"
3. Select your fork and branch
4. Write a clear description of your changes
5. Click "Create pull request"

## Code Guidelines

- **Language:** Java/Kotlin
- **Android Version:** API 26+
- **Code Style:** Follow standard Android conventions
- **Comments:** Add comments for complex logic
- **Testing:** Test your changes before submitting

## Commit Message Format

```
Type: Brief description (50 chars max)

Detailed explanation of changes (if needed).
- Point 1
- Point 2

Fixes #123 (if applicable)
```

Types:
- `feat:` - New feature
- `fix:` - Bug fix
- `docs:` - Documentation
- `style:` - Formatting
- `test:` - Testing
- `chore:` - Maintenance

## Reporting Issues

### When Creating an Issue:
1. **Title:** Be specific about the problem
2. **Description:** Include steps to reproduce
3. **Expected:** What should happen
4. **Actual:** What actually happens
5. **Environment:** Device, Android version, app version

### Example:
```
**Title:** Camera permission not being requested on Android 12

**Steps to Reproduce:**
1. Open app
2. Navigate to monitoring settings
3. Try to access camera monitoring

**Expected:** Permission dialog should appear

**Actual:** No permission dialog, feature is disabled

**Environment:**
- Device: Samsung Galaxy S21
- Android: 12
- App: 1.0
```

## Pull Request Process

1. **Before Submitting:**
   - Test your changes thoroughly
   - Update documentation if needed
   - Ensure no conflicts with main branch

2. **PR Description:**
   - Explain what and why
   - Reference related issues
   - Include any breaking changes

3. **Review Process:**
   - Maintainers will review your code
   - Address any comments or suggestions
   - Push additional commits if needed

4. **After Approval:**
   - Your PR will be merged
   - You'll be credited as a contributor

## Community Guidelines

- **Be Respectful:** Treat others with kindness
- **Be Constructive:** Provide helpful feedback
- **No Spam:** Keep discussions relevant
- **No Harassment:** We don't tolerate any form of harassment

## Questions?

- Check existing issues and discussions
- Create a new Discussion
- Ask in the community

---

**Happy Contributing! 🎉**

