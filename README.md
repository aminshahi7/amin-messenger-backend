# Amin Messenger Backend

## Cloudinary profile pictures

Set these environment variables on the backend deployment before enabling profile-picture uploads:

- `CLOUDINARY_CLOUD_NAME`
- `CLOUDINARY_API_KEY`
- `CLOUDINARY_API_SECRET`

The API secret is only read by the backend and must never be exposed in frontend code. Signup accepts an optional square-cropped image (JPEG, PNG, or WebP, up to 5 MB); the database stores the resulting Cloudinary secure URL.
