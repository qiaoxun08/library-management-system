# Database migrations

Schema migrations are managed by Flyway in:

`library-system/src/main/resources/db/migration/`

The previous bootstrap and mock SQL files were removed because they contained
destructive database operations and credential-shaped seed data. Use the
application's environment-driven bootstrap account for the first administrator,
then create fictional demo records through an explicit, separately reviewed
demo-data command.
