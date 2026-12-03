# TinyMediaManager-Plugin

## JAV catalog-code search

In the scraper settings, choose **JAV** for catalog-numbered Japanese releases.
The plugin first extracts a complete catalog code from your current search text,
queries `/jav`, and compares the returned `external_id` with that code. Fuzzy
neighbors such as `ABP-348` are not accepted as an exact match for `ABP-548`.
If no exact identity matches, it searches the **original, unmodified search text
once**. Missing/ambiguous codes go directly to the original search. Identical
requests are not repeated, and HTTP/authentication/transport errors are reported
instead of being treated as empty results. Scene and Movie searches keep their
original query route.

### Recognized code forms

- Ordinary 2–10-letter prefixes and 2–6-digit serials: `ABP-049`, `ONSD-770`,
  `SSIS-001`; hyphen, underscore, dot, space and joined forms are supported.
- Registered mixed/numeric prefixes: `T28`, `S2M`, `S2MBD`, `3DSVR`, `300MAAN`, `748SP`.
- FC2 with optional PPV, HEYZO, HEYDOUGA, explicit TOKYO-HOT and MKD/MKBD-S codes.
- Site-qualified numeric pairs for `1PONDO`/`1PON`, `CARIB`, `CARIBBEAN`, `CARIBPR`,
  `10MUSUME` and `PACOPACOMAMA`, with the site before or after the numeric pair.

All significant serial digits are preserved. For example,
`1pondo-021022_027-HD` becomes `1PONDO-021022-027`, and
`102816-001-carib-1080p` becomes `CARIB-102816-001`.
`CARIBBEAN` is not silently treated as `CARIB`. A bare numeric pair requires
matching source information in the API response; an unqualified numeric filename
is not used to guess its site. Unknown product-ID transformations and attached
letter suffixes are left to the original-title fallback. `438_emiri_01_hd` is not
interpreted as a catalog code.

Multiple different codes trigger original-title search. Repeated copies of one
code are deduplicated. Distinct TPDB releases of the same exact code remain
selectable. Exact code matches display 100%; title results use tinyMediaManager's
title/year similarity scoring. The percentage is a ranking signal, not a
statistical confidence estimate.

Local format recognition does not guarantee that TPDB indexes that format or
uses the same source labels. The ABP-548 request/response behavior has been
verified against TPDB; other format families have local regression tests and
fall back when their TPDB identity cannot be established.

### Build and test

Requires a JDK 17 or newer and Maven 3.9 or newer:

```sh
mvn clean verify
```

The artifact is `target/scraper-addon-tpdb-<version>.jar`. Java bytecode targets
Java 17, and tinyMediaManager is a provided dependency (not bundled in the JAR).
Tests use isolated content under `target/test-content` and do not access your
media library or require a TPDB token. Back up the original plugin before
manually replacing it; do not leave both versions in an addons classpath.

<!-- PROJECT SHIELDS -->


<!-- PROJECT LOGO -->
<br />
<p align="center">
  <a href="https://github.com/ThePornDatabase/TinyMediaManager-Plugin">
    <img src="https://theporndb.net/images/logo.png" alt="Logo" width="200" height="100">
  </a>

  <h3 align="center">Tiny Media Manager Metadata Plug-In</h3>

  <p align="center">
   
 

<!-- TABLE OF CONTENTS -->
<details open="open">
  <summary><h2 style="display: inline-block">Table of Contents</h2></summary>
  <ol>
    <li>
      <a href="#about-the-project">About The Project</a>
    </li>
    <li>
      <a href="#getting-started">Getting Started</a>
      <ul>
        <li><a href="#prerequisites">Prerequisites</a></li>
        <li><a href="#installation">Installation</a></li>
      </ul>
    </li>
    <li><a href="#usage">Usage</a></li>
    <li><a href="#roadmap">Roadmap</a></li>
    <li><a href="#contributing">Contributing</a></li>
    <li><a href="#contact">Contact</a></li>
    <li><a href="#acknowledgements">Acknowledgements</a></li>
  </ol>
</details>



<!-- ABOUT THE PROJECT -->
## About The Project
### Key Features
 - TMM Add-on to pull metadata from the TPDB API 
> (when available in the Database)



<!-- GETTING STARTED -->
## Getting Started



### Prerequisites
- You must HAVE tiny Media manager Installed. It can be obtained [here](https://www.tinymediamanager.org/)
- You need to have a basic understanding of how to download from git and move files around your OS.
- You should have obtained an API Token from [ThePornDB](https://theporndb.net/)

### Installation
- Windows: Download the TPDB Add-on file (one file with a jar extension.) It can be found  [here](https://github.com/ThePornDatabase/TinyMediaManager-Plugin/releases) 
- Place the jar file in the following folder can be found at: ``` C:\Users\yourusername\AppData\Local\Programs\tinyMediaManager\Addons ```
- Please note: If the addon folder does not exist, you must create it. This is not the same addon folder that the ffmpeg files are in.

- Mac: Download as described in the Windows OS instructions above.
- Place the jar file in the following folder can be found at: ``` /Applications/tinyMediaManager.app/Contents/Resources/Java/Addons ```
- Please note: If the addon folder does not exist, you must create it.

Other Operating Systems supported by TMM have not yet been tested. Please provide feedback if you have used this Add-on with another OS.



<!-- USAGE EXAMPLES -->
## Usage
Go to settings, movies, scrapers, and select the checkbox next to the TPDB logo. Uncheck any other scrapers. Paste your API key in the Scraper Options: API Key textbox. Make sure you set the NFO format for your media player under movies, NFO settings. Make any other changes to settings as desired and exit settings.
- Add the folders that contain your associated adult media as a data source and update sources. 
- Select a video from the list of files in the listbox
- Right click the video and select search and scrape
- A dialogue box will pop up showing you the search results. You can modify the search parameters until you get the desired results.
- Selecting OK will commit the results and write your NFO file/save a local poster

> For a successful match to your Scenes, filenames should be in the format best recognized by the API. See the namer tool that is also part of this project.
> Movies are not currently supported using this Addon with the API. Please see our other tools [here](https://theporndb.net/tools)


<!-- ROADMAP -->
## Roadmap

Check back later


<!-- CONTRIBUTING -->
## Contributing
- Join the [Discord](https://theporndb.net/discord) server and collaborate
- [Donate](https://theporndb.net/donate) to the project

<!-- CONTACT -->
## Contact
Contact us on [Discord](https://theporndb.net/discord)



<!-- ACKNOWLEDGEMENTS -->
## Acknowledgements
Thanks to DirtyRacer for creating this. 
