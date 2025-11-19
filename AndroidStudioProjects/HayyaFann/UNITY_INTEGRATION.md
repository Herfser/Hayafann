## Unity ↔ Android Integration Guide

### Launching the 3D Gallery
1. Sign in as a Buyer and ensure at least one document exists in `art_pieces` with `isAvailable = true`.
2. Tap **Enter 3D Gallery**. The app queries Firestore, stores the payload in `UnityGalleryState`, and starts `UnityPlayerActivity`.
3. Artists can do the same; only their pieces are fetched. The payload schema lives in `UnityBridge.buildGalleryPayload`.

### Payload contract
```json
{
  "role": "Buyer|Artist",
  "userId": "<firebase uid>",
  "art": [
    {
      "artId": "...",
      "artistId": "...",
      "artistName": "...",
      "title": "...",
      "description": "...",
      "price": 5000.0,
      "imageUrl": "...",
      "unityObjectId": "GalleryArt01",
      "isAvailable": true
    }
  ]
}
```

Unity reads this via `GalleryAndroidBridge`, maps `unityObjectId` to the scene objects, and renders contextual UI through `ArtworkPopupUI`.

### Unity → Android events
| Event | Origin | Android handler | Result |
| --- | --- | --- | --- |
| `RequestPurchase(artId)` | `ArtworkPopupUI` buy button | `UnityEventHandler.onArtBuyRequested` | Unity closes and `BuyerGalleryActivity` opens with the art pre-selected; as soon as the piece loads the real M‑Pesa STK flow (via `PurchaseCoordinator`) prompts the user for a phone number and fires the sandbox request. |
| `RequestChat(artId)` | Chat button | `UnityEventHandler.onChatWithArtistRequested` | Unity closes and `ChatActivity` opens on the correct Buyer ↔ Artist thread. |

### Testing checklist
- Buyer role: approach an artwork, verify details + Buy/Chat buttons. Trigger both actions and confirm Firestore documents update (orders/payments) and chats stream.
- Artist role: same walkthrough, ensuring Buy/Chat buttons stay hidden and the new **Upload Art** button from `ArtistHomeActivity` routes correctly.
- Background audio: ensure music loops across scene loads (script `BackgroundMusicController`).
- Editor fallback: if Unity payload is missing, `ArtworkTrigger` reverts to inspector data, so play mode in the editor still works.

### How to refresh payload without restarting Unity
If the Android side needs to push an updated payload (e.g., after an upload), call:
```kotlin
UnityPlayer.UnitySendMessage("GalleryAndroidBridge", "InitFromJson", payloadJson)
```
which will rehydrate `GalleryDataManager` without reloading the scene.

