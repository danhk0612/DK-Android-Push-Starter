"""Send one diagnostic FCM message to an explicitly selected test installation."""
import argparse
import os
from pathlib import Path
import sqlite3
import sys
from uuid import uuid4


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--db", default=os.getenv("DK_PUSH_TEST_DB"), required=not os.getenv("DK_PUSH_TEST_DB"))
    parser.add_argument("--id", help="registration ID (omit to list targets)")
    parser.add_argument("--kind", choices=["notification", "data", "mixed"], default="data")
    mode = parser.add_mutually_exclusive_group()
    mode.add_argument("--send", action="store_true", help="deliver to this device")
    mode.add_argument("--validate-only", action="store_true", help="ask FCM to validate without delivery")
    args = parser.parse_args()
    path = Path(args.db).resolve()
    with sqlite3.connect(path.as_uri() + "?mode=ro", uri=True) as db:
        if not args.id:
            if args.send or args.validate_only:
                parser.error("select one target with --id")
            for row in db.execute("SELECT id, app, revision FROM registrations ORDER BY id"):
                print(*row)
            return
        row = db.execute("SELECT token FROM registrations WHERE id=?", (args.id,)).fetchone()
    if not row:
        parser.error("unknown registration ID")
    message_id = str(uuid4())
    title, body = "DK Push Test", f"{args.kind} / {message_id[:8]}"
    data = {"id": message_id, "type": "update", "item": body, "action": "open_message"}
    if args.kind == "mixed":
        data.update(title=title, body=body)
    if not (args.send or args.validate_only):
        print("Preview:", args.kind, message_id, "(no delivery)")
        return

    import firebase_admin
    from firebase_admin import messaging
    firebase_admin.initialize_app()
    message = messaging.Message(token=row[0],
        notification=messaging.Notification(title=title, body=body) if args.kind != "data" else None,
        data=data if args.kind != "notification" else None,
        android=messaging.AndroidConfig(priority="high"))
    result = messaging.send(message, dry_run=args.validate_only)
    print("Validated" if args.validate_only else "Accepted by FCM", result)


if __name__ == "__main__":
    try:
        main()
    except Exception as exc:
        print("Test failed:", type(exc).__name__, getattr(exc, "code", ""), file=sys.stderr)
        sys.exit(1)
