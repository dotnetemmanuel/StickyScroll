# StickyScroll

A JetBrains IDE plugin that adds a sticky header to the Project Tool Window, showing the current folder name as you scroll through the project tree.

## Features

- **Sticky Folder Header**: Displays the name of the currently visible folder at the top of the Project tree
- **Auto-updating**: Updates automatically as you scroll, expand/collapse folders, or change selection
- **Works Everywhere**: Compatible with all JetBrains IDEs (IntelliJ IDEA, WebStorm, PyCharm, PhpStorm, RubyMine, GoLand, CLion, Rider, Android Studio, etc.)
- **Theme-aware**: Adapts to your IDE's light or dark theme
- **Toggleable**: Enable/disable via **Tools → Toggle Sticky Project Header**
- **Persistent**: Remembers your preference across IDE restarts

## Installation

### Method 1: Install from Disk (Recommended)

1. **Download** the plugin ZIP file from `build/distributions/StickyScroll-1.0.0.zip`
2. Open your JetBrains IDE (IntelliJ IDEA, WebStorm, PyCharm, etc.)
3. Go to:
   - **Windows/Linux**: File → Settings → Plugins
   - **macOS**: IntelliJ IDEA → Preferences → Plugins
4. Click the **⚙️ gear icon** → **Install Plugin from Disk...**
5. Select the `StickyScroll-1.0.0.zip` file
6. Click **OK** and **restart your IDE**

### Method 2: Copy to Plugins Directory

Alternatively, extract the ZIP and copy the `StickyScroll` folder to your IDE's plugins directory:

- **Windows**: `%APPDATA%\JetBrains\<Product><Version>\plugins\`
- **macOS**: `~/Library/Application Support/JetBrains/<Product><Version>/plugins/`
- **Linux**: `~/.local/share/JetBrains/<Product><Version>/plugins/`

Then restart your IDE.

## Usage

Once installed, the sticky header will automatically appear at the top of your Project Tool Window.

### How to Use

1. Open the **Project** tool window (Alt+1 on Windows/Linux, Cmd+1 on macOS)
2. The sticky header appears at the top showing the current folder
3. **Scroll** through the project tree - the header updates to show the topmost visible folder
4. **Toggle** the feature: **Tools → Toggle Sticky Project Header**

### What the Header Shows

- **Folder name** when a directory is at the top
- **Parent folder name** when a file is at the top
- **"Project"** when at the root level

## Building from Source

### Prerequisites

- JDK 17 or higher

### Build Commands

```bash
# Set JAVA_HOME (adjust path to your JDK installation)
export JAVA_HOME=/c/Users/emman/.jdks/ms-21.0.9
export PATH=$JAVA_HOME/bin:$PATH

# Build the plugin
./gradlew clean buildPlugin

# The built plugin will be at:
# - build/distributions/StickyScroll-1.0.0.zip ← Use this for installation
# - build/libs/StickyScroll-1.0.0.jar
```

### Test in IDE Sandbox

```bash
./gradlew runIde
```

## Requirements

- **JetBrains IDE**: Version 2023.2 (232) or later
- **Compatible with**: IntelliJ IDEA, WebStorm, PyCharm, PhpStorm, RubyMine, GoLand, CLion, Rider, Android Studio, and all other IntelliJ Platform-based IDEs

## Configuration

The plugin stores its enabled/disabled state per project in the IDE's properties component. The setting persists across IDE restarts.

## Troubleshooting

**Q: The sticky header doesn't appear**
- Make sure the plugin is enabled in Settings → Plugins
- Try toggling it via Tools → Toggle Sticky Project Header
- Restart your IDE

**Q: The header shows "Project" all the time**
- This is normal at the root level or when no specific folder is visible
- Try scrolling down into nested folders

**Q: How do I uninstall?**
- Go to Settings → Plugins → Installed
- Find "StickyScroll"
- Click the gear icon → Uninstall
- Restart your IDE

## License

MIT License

Copyright (c) 2024

Permission is hereby granted, free of charge, to any person obtaining a copy of this software and associated documentation files (the "Software"), to deal in the Software without restriction, including without limitation the rights to use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.

