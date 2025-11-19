using UnityEngine;

public class GalleryAndroidBridge : MonoBehaviour
{
    private const string PayloadKey = "GALLERY_JSON";

    private void Start()
    {
#if UNITY_ANDROID && !UNITY_EDITOR
        TryLoadPayloadFromIntent();
#endif
    }

    private void TryLoadPayloadFromIntent()
    {
        try
        {
            using (var unityPlayer = new AndroidJavaClass("com.unity3d.player.UnityPlayer"))
            {
                var activity = unityPlayer.GetStatic<AndroidJavaObject>("currentActivity");
                var intent = activity?.Call<AndroidJavaObject>("getIntent");
                var payload = intent?.Call<string>("getStringExtra", PayloadKey);
                if (!string.IsNullOrEmpty(payload))
                {
                    GalleryDataManager.Instance.InitFromJson(payload);
                }
            }
        }
        catch (AndroidJavaException ex)
        {
            Debug.LogError($"Failed to read gallery payload from intent: {ex.Message}");
        }
    }

    // Called via UnitySendMessage from Android if the payload needs to be refreshed.
    public void InitFromJson(string payload)
    {
        GalleryDataManager.Instance.InitFromJson(payload);
    }
}

