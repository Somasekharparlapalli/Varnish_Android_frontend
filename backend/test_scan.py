import requests

with open('uploads/scan.jpg', 'rb') as f:
    files = {'file': f}
    # backend likely runs on port 8000 or 5000 standard
    try:
        r = requests.post('http://127.0.0.1:8000/scan', files=files)
        print(r.status_code)
        print(r.text)
    except Exception as e:
        print(f"Error: {e}")
