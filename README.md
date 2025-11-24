Fantasy Football AI Analyzer (Backend Code)
============================================
This repository contains the backend Java classes I wrote for my Fantasy Football AI Analyzer.  
These classes handle all the data work behind the scenes:

- Fetching roster and player data from the Sleeper API  
- Caching players for faster lookups  
- Parsing league, roster, and player details  
- Preparing everything into a clean format  
- Sending the final data to Grok (xAI) for analysis

This repo only includes the backend logic, not the full application or any runnable code.  
I’m just showcasing the core classes that do all the data processing.

Included files:
- Players.java  
- Rosters.java  
- Username.java  
- GrokSendMessage.java  

Technologies used:
- Java  
- Sleeper API  
- xAI Grok API  
- JSON.org
- AWS EC2

These classes power the data flow for my AI Fantasy Football tool and show how I handle API calls, caching, JSON parsing, and preparing structured data for an LLM.

The full application (including the Telegram bot) runs on an AWS EC2 instance, but only the backend logic is shown here.
