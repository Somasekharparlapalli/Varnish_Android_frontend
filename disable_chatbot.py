import os

directory = r"c:\Users\somasekhar reddy\AndroidStudioProjects\varnish\app\src\main\res\layout"
files = [f for f in os.listdir(directory) if f.endswith(".xml")]

for filename in files:
    filepath = os.path.join(directory, filename)
    if os.path.exists(filepath):
        with open(filepath, 'r', encoding='utf-8') as f:
            content = f.read()
        
        # Check if fabChat is in the file
        if 'android:id="@+id/fabChat"' in content:
            # We add gone after id
            content = content.replace(
                'android:id="@+id/fabChat"',
                'android:id="@+id/fabChat"\n        android:visibility="gone"'
            )
            with open(filepath, 'w', encoding='utf-8') as f:
                f.write(content)
            print(f"Updated {filename}")
        else:
            print(f"No fabChat in {filename}")
    else:
        print(f"File missing: {filename}")
