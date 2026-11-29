"""
28 harf ovozini MinIO'ga yuklab, harflarga biriktiradi.
Faqat admin panel ishlatadigan oddiy API dan foydalanadi, qo'shimcha kutubxona kerak emas.

    python3 infra/upload_letter_audio.py --url http://localhost:8080 --user admin --folder design/prototip/audio/harf

Papkada 00.mp3 ... 27.mp3 fayllari bo'lishi kerak (00 = Alif, 27 = Yā).
"""
import argparse
import getpass
import json
import os
import urllib.request


def call(method, url, token=None, body=None):
    data = None if body is None else json.dumps(body).encode()
    request = urllib.request.Request(url, data=data, method=method)
    request.add_header("Content-Type", "application/json")
    if token:
        request.add_header("Authorization", "Bearer " + token)
    with urllib.request.urlopen(request) as response:
        text = response.read()
        return json.loads(text) if text else None


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--url", default="http://localhost:8080")
    parser.add_argument("--user", default="admin")
    parser.add_argument("--folder", default="design/prototip/audio/harf")
    args = parser.parse_args()

    password = os.environ.get("ARABIFY_ADMIN_PASSWORD") or getpass.getpass("Admin paroli: ")
    token = call("POST", args.url + "/api/admin/auth/login", body={"username": args.user, "password": password})["token"]

    letters = call("GET", args.url + "/api/admin/letters", token)
    for row in letters:
        letter = row["view"]
        path = os.path.join(args.folder, "%02d.mp3" % (letter["position"] - 1))
        if not os.path.exists(path):
            print("topilmadi:", path)
            continue

        # 1) imzolangan havola olamiz, 2) faylni MinIO'ga yuboramiz
        upload = call("POST", args.url + "/api/admin/files/upload-url", token,
                      {"folder": "audio", "fileName": os.path.basename(path), "contentType": "audio/mpeg"})
        with open(path, "rb") as f:
            put = urllib.request.Request(upload["uploadUrl"], data=f.read(), method="PUT")
            put.add_header("Content-Type", "audio/mpeg")
            urllib.request.urlopen(put).read()

        # 3) harfga yangi kalitni yozamiz (qolgan maydonlar o'zgarmaydi)
        form = {key: letter[key] for key in ["glyph", "name", "arabicName", "sound", "ipa", "joinsLeft", "pose", "hint", "steps", "tip"]}
        form["audioKey"] = upload["objectKey"]
        call("PUT", args.url + "/api/admin/letters/" + str(letter["id"]), token, form)
        print("yuklandi:", letter["glyph"], letter["name"])


if __name__ == "__main__":
    main()
