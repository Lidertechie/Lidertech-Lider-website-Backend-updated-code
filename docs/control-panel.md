# Website control panel

The website header links to /admin-content.html. Administrators sign in with their email and password, then enter a six-digit code delivered to the configured verification recipient. Codes expire after five minutes and can be used once. Verified sessions expire after 30 minutes.

The panel manages homepage banners, product details and images, About Us text and the Support Portal URL. Save draft keeps changes private. Publish changes makes the draft public. Uploaded PNG and JPEG images are re-encoded as PNG and limited to 12 MB and 25 megapixels on upload.

## Setup

1. Back up the database and apply docs/site-content-migration.sql to the website MySQL database.
2. Configure DB_URL, DB_USERNAME, DB_PASSWORD and a new random JWT_SECRET of at least 32 bytes. Configure MAIL_HOST, MAIL_PORT, MAIL_USERNAME, MAIL_PASSWORD and CONTROL_MAIL_FROM for an SMTP account permitted to send verification messages. Configure the existing INQUIRY_NOTIFICATION_EMAIL and CORS_ORIGINS settings as well.
3. Ensure the intended administrator exists in the users table with role ADMIN, is_active enabled, a valid email and a BCrypt password hash. Provision the first account through a trusted database administration process. Never store a plaintext password.
4. Serve the built website and route /api/ to the Spring service on the same HTTPS origin. Serve admin-content.html and the editor assets as static files before the SPA fallback. Restrict database and SMTP access to the service.
5. Verify real email delivery and the complete sign-in, draft, publish and sign-out flows in staging. Rotate any previously exposed credentials and JWT secrets before release.

The verification challenges and rate limits are held in application memory. Run one API instance or implement shared challenge and rate-limit storage before scaling across instances. Configure trusted proxy handling, HTTPS, monitoring, database backups and a production security review before public launch. Signing out clears the browser session token. Existing tokens expire within 30 minutes.

## Security configuration

- Verification codes go to krishnapandianc@gmail.com by default. Set CONTROL_OTP_EMAIL only to override the initial recipient before a change is saved. A recipient change in Security settings requires an authenticated administrator, their password, the special PIN in CONTROL_CHANGE_PIN, and a new code sent to the current recipient. Store the supplied PIN in a secret manager.
- Set CONTROL_DATA_KEY to a base64-encoded, cryptographically random 32-byte key. The API refuses to start without it. It encrypts CMS drafts, published content, media, private uploads and saved OTP recipients using AES-256-GCM. Store the key separately from database backups and maintain a tested recovery and rotation procedure.
- Configure encrypted database disks, backups and snapshots for the remaining website records, including account and application information. Configure verified TLS for database connections and HTTPS for all website traffic. Passwords use BCrypt. Public website content remains readable to visitors by design.
- Configure a private ClamAV daemon using SCANNER_HOST and SCANNER_PORT. Image and PDF uploads fail closed when scanning is unavailable. Keep the scanner and signatures updated. Uploaded images are decoded and re-encoded, and resumes are served as authenticated downloads.
- Career resumes now accept PDF files up to 5 MB. Existing external resume links require manual review. Revoke the old unsigned Cloudinary upload preset if it is still enabled. Schedule retention and cleanup of abandoned uploads and review access to applicant data.
- No system can guarantee protection from every virus or attack. Patch dependencies and infrastructure, monitor security events, run regular security reviews and test backups. Restrict direct access to the API and scanner. Configure trusted reverse-proxy handling and rate limiting at the edge.

The local review server uses a simulated verification code displayed in the browser. It does not send email or provide production malware scanning. Real SMTP delivery, ClamAV, HTTPS and encrypted database storage must be verified in staging before launch.
