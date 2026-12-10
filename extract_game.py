
import argparse
import zipfile
from pathlib import Path, PurePosixPath


def extract_game(zip_path, output_dir):
    archive = Path(zip_path)
    destination = Path(output_dir).resolve()

    if not archive.exists():
        raise FileNotFoundError(
            f"ملف الضغط غير موجود: {archive}"
        )

    if not zipfile.is_zipfile(archive):
        raise ValueError("الملف ليس ملف ZIP صالحًا")

    destination.mkdir(parents=True, exist_ok=True)

    extracted = 0

    with zipfile.ZipFile(archive, "r") as zip_ref:
        for item in zip_ref.infolist():

            if item.is_dir():
                continue

            # منع الملفات التي تحاول الخروج من مجلد الاستخراج
            relative_path = PurePosixPath(item.filename)

            if relative_path.is_absolute() or ".." in relative_path.parts:
                raise ValueError(
                    f"مسار غير آمن داخل الملف: {item.filename}"
                )

            target = (destination / Path(*relative_path.parts)).resolve()

            if destination not in target.parents and target != destination:
                raise ValueError(
                    f"مسار غير مسموح: {item.filename}"
                )

            target.parent.mkdir(parents=True, exist_ok=True)

            with zip_ref.open(item) as source:
                with open(target, "wb") as output:
                    output.write(source.read())

            extracted += 1
            print(f"تم استخراج: {item.filename}")

    print("\nاكتمل فك الضغط بنجاح!")
    print(f"عدد الملفات: {extracted}")
    print(f"المجلد: {destination}")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(
        description="فك ضغط ملفات لعبة بنك الحظ"
    )

    parser.add_argument("zip_file", help="مسار ملف ZIP")
    parser.add_argument(
        "--output",
        default="game_files",
        help="مجلد استخراج الملفات"
    )

    args = parser.parse_args()

    try:
        extract_game(args.zip_file, args.output)
    except Exception as error:
        print(f"\nحدث خطأ: {error}")
        raise SystemExit(1)
      
