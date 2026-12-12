# Put GoRent online (Railway + Brevo email)

Everything below is done from the `gorent` folder. No GitHub access needed.

## 1a. Email with your own domain (Resend, free: 3000/month) - RECOMMENDED if you own a domain
1. Sign up at resend.com. Domains > Add Domain > type your domain (e.g. gorent.xyz).
2. Resend shows DNS records (TXT/MX). Add them in your domain provider's DNS page, then press Verify (can take 5-60 minutes).
3. API Keys > Create API Key (Sending access). Copy it (starts with `re_`).
4. In Railway variables add: RESEND_API_KEY = (that key) and MAIL_USERNAME = noreply@yourdomain

## 1b. Email with Brevo (free: 300 emails/day, needs phone verification)
1. Sign up at brevo.com.
2. Senders & IP > Senders > Add a sender: use your Gmail address, then click the verify link Brevo emails you.
3. SMTP & API > API Keys > Generate a new API key. Copy it (starts with `xkeysib-`).

## 2. Hosting (Railway, about $5/month)
1. Sign up at railway.com and add the Hobby plan.
2. Install Node.js (nodejs.org), then in Command Prompt:
   npm install -g @railway/cli
   railway login
3. In Command Prompt, go into the app folder:
   cd %USERPROFILE%\Desktop\GoRent-Backend\gorent
   railway init          (name it gorent)
   railway up            (first build takes ~5 minutes)
4. In the Railway website, open the project > the service > Variables, add:
   BREVO_API_KEY = (the xkeysib- key)
   MAIL_USERNAME = (the Gmail address you verified in Brevo)
5. Real database: in the Railway project click "+ New" > Database > MySQL. Then open the gorent service > Variables and add these five (type exactly, Railway fills in the values from the MySQL service):
   MYSQLHOST     = ${{MySQL.MYSQLHOST}}
   MYSQLPORT     = ${{MySQL.MYSQLPORT}}
   MYSQLDATABASE = ${{MySQL.MYSQLDATABASE}}
   MYSQLUSER     = ${{MySQL.MYSQLUSER}}
   MYSQLPASSWORD = ${{MySQL.MYSQLPASSWORD}}
   (If your MySQL service has a different name than "MySQL", use that name in the ${{ }} part.)
6. Keep uploaded car photos: gorent service > Settings > Volumes > New Volume > mount path /app/uploads.
7. Service > Settings > Networking > Generate Domain. That https link is your website.

## Notes
- Data is kept in MySQL: accounts, cars and rentals survive restarts and redeploys. The first start creates the tables, loads cities/streets, and adds 7 demo users and 12 demo cars (password Demo@1234).
- To start with NO demo users/cars, add the variable SEED_DEMO = false BEFORE the first start.
- To update after code changes: run `railway up` again.
- Never commit .env or API keys.
