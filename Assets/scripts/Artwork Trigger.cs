using UnityEngine;

public class ArtworkTrigger : MonoBehaviour
{
    public ArtworkPopupUI popupUI;
    public ArtworkData artworkData;
    public string unityObjectId;
    public ArtworkHighlighter highlighter;
    public bool highlightOnFocus = true;

    private void Awake()
    {
        if (string.IsNullOrEmpty(unityObjectId))
        {
            unityObjectId = gameObject.name;
        }
    }

    private void OnTriggerEnter(Collider other)
    {
        Debug.Log($"[Trigger ENTER] {other.name}");

        if (other.CompareTag("Player") && popupUI != null)
        {
            var data = GetArtworkData();
            if (data != null)
            {
                Debug.Log("[Trigger] Showing artwork popup");
                popupUI.Show(data);
            }
        }

        if (highlightOnFocus && other.CompareTag("Player"))
        {
            highlighter?.SetHighlight(true);
        }
    }

    private void OnTriggerExit(Collider other)
    {
        Debug.Log($"[Trigger EXIT] {other.name}");

        if (other.CompareTag("Player") && popupUI != null)
        {
            Debug.Log("[Trigger] Hiding artwork popup");
            popupUI.Hide();
        }

        if (highlightOnFocus && other.CompareTag("Player"))
        {
            highlighter?.SetHighlight(false);
        }
    }

    private ArtworkData GetArtworkData()
    {
        var manager = GalleryDataManager.Instance;
        if (manager != null)
        {
            var data = manager.GetArtwork(unityObjectId);
            if (data != null)
            {
                return data;
            }
        }

        return artworkData;
    }
}
