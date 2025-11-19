using UnityEngine;

public class GalleryRuntimeBootstrap : MonoBehaviour
{
    [RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.BeforeSceneLoad)]
    private static void EnsureRuntime()
    {
        if (GalleryDataManager.Instance == null)
        {
            var managerObject = new GameObject("GalleryDataManager");
            managerObject.AddComponent<GalleryDataManager>();
        }

        if (FindObjectOfType<GalleryAndroidBridge>() == null)
        {
            var bridgeObject = new GameObject("GalleryAndroidBridge");
            bridgeObject.AddComponent<GalleryAndroidBridge>();
            Object.DontDestroyOnLoad(bridgeObject);
        }
    }
}

