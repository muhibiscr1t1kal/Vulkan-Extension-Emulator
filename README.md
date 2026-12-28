![Mod Icon](.github/images/vulkanextensionemulator-icon.png)

# Vulkan Extension Emulator (VEE)

A Vulkan compatibility layer that enables support for missing Vulkan extensions and features through emulation, expanding compatibility across a wider range of devices.

# Download
Download VEE On Curseforge: https://www.curseforge.com/minecraft/mc-mods/vulkan-extension-emulator

Or,

Download VEE On GitHub: Download The Jar from the releases section according to your target Minecraft version. (Normal Jar, Not Sources Jar)

# Building 🛠️
- If You Haven't Installed git yet then download it by executing:


pkg install  git

- Pull VEE Source code in your terminal by executing:

- 
git clone https://github.com/muhibiscr1t1kal/Vulkan-Extension-Emulator


- Then Open The Directory:


cd Vulkan-Extension-Emulator


- Make Gradle Wrapper Executable:


chmod +x gradlew


- Build:
./gradlew build

Or, 

- You can use the one command method. Execute:

git clone https://github.com/muhibiscr1t1kal/Vulkan-Extension-Emulator && cd Vulkan-Extension-Emulator && chmod +x gradlew && ./gradlew build

The jars will stored be in Vulkan-Extension-Emulator/build/libs

# ❔ Why This Mod Is Made?
Following With The Release Of Minecraft 26.2 And It's Snapshots, Now The Game Features A Vulkan API To Choose As Graphics API. The Goal Of Adding Vulkan Is To Improve The Performance And Stability Of The Game. While Most Modern PCs And Laptops Support Vulkan, Some Older Devices Don't. Vulkan Extension Emulator (VEE) Allows Players With Unsupported Devices And Missing Vulkan Extensions To Play The Game With Vulkan API. Also Mojang Has Officially Stated That After Enough Testing, Vulkan Will Be The Main Graphics API And OpenGL Will Be Removed. This Mod Is Aimed To Make Vulkan API Useable Across A More Wider Range Of Devices.

# ⚙️ How Does This Mod Work?
In The Technical Side, Nothing Much Complex. This Mod Uses Virtual Software Emulation To Emulate The Missing Extensions And Features To Run Vulkan API. It Includes:

- VK_KHR_dynamic_rendering (Removed In v0.0.6)
- VK_KHR_synchronization2
- VK_KHR_push_descriptor (Removed In v0.0.6)
- VK_EXT_vertex_attribute_divisor
- VK_EXT_multi_draw
- fillModeNonSolid
- Other Vulkan Features
- Vulkan 1.2 Emulation

Also This Mod Has A Fallback System According To Your Graphics Driver Abilities. It Won't Emulate The Extensions Or Features That Your Driver Is Capable Of. It Will Only Emulate The Ones Missing Or Not Present. Which Means It Doesn't Stop Your GPU And Driver From Using It's Own Capabilities.

# ⚠️ Caution

- This Mod Is Still In Experimental Stage So Bugs Can Occur.

- This Mod Is Made To Work On As Much Devices As Possible, However It's Not Guaranteed To Work On All Devices.

- Performance May Vary Depending On Device, GPU And Graphics Driver.

# 👍 Recommendations
This Mod Is Also Supported With Using Sodium With Vulkan API. So It's Recommended To Use It With [Sodium](https://modrinth.com/mod/sodium) For A Overall Stable Experience. More Performance Mods Can Be Added For Further Better Experience. Also Consider Updating And Using The Latest Vulkan Driver For Best Possible Compatibility And Performance.

# 🌅 Shaders Support
VEE Fully Supports Shaders. Download [Vitrail Shaders](https://modrinth.com/project/oSIKhgz3) And Sodium And Use Shaders. But If You Encounter Any Graphical Issues Or Bugs, That Could Be Caused By Device GPU Weakness. Although It's Not Supposed To Happen.

# ✅ Permissions
The Mod Is Mainly Made To Help Players, So It's Open-Source And Licensed MIT. What About Modpack Permission? GRANTED!

Thank You And Enjoy!
