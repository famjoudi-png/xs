# X Studio System Instructions & Developer Guidelines

## Workspace Identity
This project represents the X Studio Universal Content OS — a decoupled, Persian-first Jetpack Compose application featuring an isolated Headless CMS Admin Portal, AI-powered content remixers, and Firestore Realtime collaboration engines.

## Architectural Guidelines
- **UI OS Layer**: User dashboard, interactive media feeds, project remixer, and profile management.
- **CMS Decoupled Endpoint**: Hosted under `Screen.CMS_PORTAL` (`/cms_admin_portal`) with passkey token verification.
- **Cursor Export Engine**: Dedicated data packager producing structured JSON schemas and automation workflows for external IDE integration.
- **RTL & Persian First**: All Compose UI components support seamless English / Persian localization with high-contrast dark themes.
