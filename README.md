# Amin Messenger Backend

## Cloudinary profile pictures

Set these environment variables on the backend deployment before enabling profile-picture uploads:

- `CLOUDINARY_CLOUD_NAME`
- `CLOUDINARY_API_KEY`
- `CLOUDINARY_API_SECRET`

The API secret is only read by the backend and must never be exposed in frontend code. Signup accepts an optional square-cropped image (JPEG, PNG, or WebP, up to 5 MB); the database stores the resulting Cloudinary secure URL.

Configure these values in the backend deployment environment; do not put Cloudinary credentials in `application.properties`. If they are missing, signup without a picture remains available, while profile-picture uploads return a configuration error.
