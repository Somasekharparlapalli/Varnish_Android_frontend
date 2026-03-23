import os

directory = r"c:\Users\somasekhar reddy\AndroidStudioProjects\varnish\app\src\main\res\layout"
files = [f for f in os.listdir(directory) if f.endswith(".xml")]

for filename in files:
    filepath = os.path.join(directory, filename)
    if os.path.exists(filepath):
        with open(filepath, 'r', encoding='utf-8') as f:
            content = f.read()
        
        # Check if the duplicate exists
        duplicate_string = 'android:visibility="gone"\n        android:visibility="gone"'
        if duplicate_string in content:
            content = content.replace(duplicate_string, 'android:visibility="gone"')
            with open(filepath, 'w', encoding='utf-8') as f:
                f.write(content)
            print(f"Fixed duplicate in {filename}")
        else:
            # Fallback for just multiple visibility statements being together on separate lines
            lines = content.splitlines()
            new_lines = []
            skip_count = 0
            for i in range(len(lines)):
                if skip_count > 0:
                    skip_count -= 1
                    continue
                if i < len(lines) - 1 and 'android:visibility="gone"' in lines[i] and 'android:visibility="gone"' in lines[i+1]:
                    new_lines.append(lines[i]) # Keep only the first one
                    skip_count = 1
                else:
                    new_lines.append(lines[i])
            
            new_content = "\n".join(new_lines)
            if new_content != content:
                with open(filepath, 'w', encoding='utf-8') as f:
                    f.write(new_content)
                print(f"Fixed with lines iteration in {filename}")
print("Cleanup done.")
