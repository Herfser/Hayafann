using UnityEngine;

public static class AndroidUnityBridge
{
#if UNITY_ANDROID && !UNITY_EDITOR
    private static AndroidJavaClass _handlerClass;

    private static AndroidJavaClass HandlerClass
    {
        get
        {
            if (_handlerClass == null)
            {
                _handlerClass = new AndroidJavaClass("com.example.hayyafann.unity.UnityEventHandler");
            }
            return _handlerClass;
        }
    }
#endif

    public static void RequestPurchase(string artId)
    {
#if UNITY_ANDROID && !UNITY_EDITOR
        HandlerClass?.CallStatic("onArtBuyRequested", artId);
#else
        Debug.Log($"[UnityBridge] Purchase requested for {artId}");
#endif
    }

    public static void RequestChat(string artId)
    {
#if UNITY_ANDROID && !UNITY_EDITOR
        HandlerClass?.CallStatic("onChatWithArtistRequested", artId);
#else
        Debug.Log($"[UnityBridge] Chat requested for {artId}");
#endif
    }
}

