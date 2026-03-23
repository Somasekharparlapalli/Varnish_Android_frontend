import asyncio
from fastapi import UploadFile
from main import scan

async def test():
    try:
        f = open('uploads/scan.jpg', 'rb')
        file = UploadFile(filename='scan.jpg', file=f)
        # Call directly
        res = await scan(file=file)
        print("RESULT_DICTIONARY_JSON_START")
        print(res)
        print("RESULT_DICTIONARY_JSON_END")
    except Exception as e:
        print(f"Error: {e}")

asyncio.run(test())
