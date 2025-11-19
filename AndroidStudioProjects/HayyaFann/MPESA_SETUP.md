## M-Pesa Sandbox Setup

1. **Create/locate your Daraja app**  
   - Portal: <https://developer.safaricom.co.ke/daraja/apis/post/safaricom-sandbox>  
   - Use the *Ziraa-sandbox-Inmo* app (screenshot) or create a new sandbox app.

2. **Copy credentials into `local.properties` (never commit these!)**
   ```properties
   MPESA_CONSUMER_KEY=your_consumer_key
   MPESA_CONSUMER_SECRET=your_consumer_secret
   MPESA_PASSKEY=your_lipa_na_mpesa_passkey
   MPESA_SHORTCODE=174379
   MPESA_CALLBACK_URL=https://example.com/mpesa/callback
   MPESA_ENVIRONMENT=sandbox
   ```
   - For production, set `MPESA_ENVIRONMENT=production` plus your live shortcode & passkey.  
   - Callback URL can point to a Firebase Cloud Function or any HTTPS endpoint that will receive the asynchronous payment results. For local testing use a tunnelling service such as `https://<ngrok-id>.ngrok.io/mpesa/callback`.

3. **Sync Gradle**  
   BuildConfig now exposes these values to the app (`BuildConfig.MPESA_*`). The Unity/Android bridge reads from them at runtime.

4. **Trigger an STK push from the app**  
   - Log in as a Buyer, tap an artwork → **Buy**.  
   - Enter a test phone in international format `2547XXXXXXXX`. Use the sandbox simulator phone number (254708374149) if you don’t have a real Safaricom line attached to the sandbox.  
   - The app writes an `orders` and `payments` doc (status `stk_push_sent`) and calls the Daraja STK endpoint. You’ll see the prompt on the simulator and in the Daraja dashboard logs.

5. **Monitor responses**  
   - Immediate API response is stored on the payment doc (`checkoutRequestId`, `merchantRequestId`, `responseDescription`).  
   - When your callback endpoint receives the asynchronous result, update the same Firestore doc (`status = "completed"` or `"failed"`) and set `mpesaReference` to the `MpesaReceiptNumber`.

6. **Unity flow**  
   - Unity → Android buy events still open the native checkout dialog automatically, so the same STK flow runs even when the user starts inside the 3D gallery.

> **Security note:** Never commit real keys or callback URLs. The `local.properties` approach keeps secrets on each developer machine while still letting CI inject them via environment variables if needed.

