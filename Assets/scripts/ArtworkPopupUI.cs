using UnityEngine;
using UnityEngine.UI;

public class ArtworkPopupUI : MonoBehaviour
{
    [Header("UI References")]
    public Text pieceNameText;
    public Text artistNameText;
    public Text descriptionText;
    public Text priceText;
    public Button buyNowButton;
    public Button chatButton;
    public Image backgroundPanel;
    public Image accentStripe;

    [Header("Styling")]
    [ColorUsage(true, true)] public Color royalPurple = new Color(0.247f, 0.129f, 0.471f);
    public Color accentColor = new Color(0.949f, 0.725f, 0.365f);
    public Color textColor = Color.white;
    public FontStyle titleStyle = FontStyle.Bold;

    [Header("Animation")]
    public CanvasGroup canvasGroup;
    public float fadeDuration = 0.25f;
    public Vector3 slideOffset = new Vector3(0f, -20f, 0f);

    private ArtworkData currentArtwork;
    private Coroutine transitionRoutine;
    private Vector3 initialPosition;

    private void Awake()
    {
        if (canvasGroup == null)
        {
            canvasGroup = gameObject.GetComponent<CanvasGroup>();
            if (canvasGroup == null)
                canvasGroup = gameObject.AddComponent<CanvasGroup>();
        }

        canvasGroup.alpha = 0f;
        gameObject.SetActive(false);
        initialPosition = transform.localPosition;

        ApplyTheme();

        if (buyNowButton != null)
            buyNowButton.onClick.AddListener(OnBuyNow);

        if (chatButton != null)
            chatButton.onClick.AddListener(OnChat);
    }

    private void ApplyTheme()
    {
        if (backgroundPanel != null)
        {
            backgroundPanel.color = royalPurple;
        }

        if (accentStripe != null)
        {
            accentStripe.color = accentColor;
        }

        if (pieceNameText != null)
        {
            pieceNameText.color = textColor;
            pieceNameText.fontStyle = titleStyle;
        }

        if (artistNameText != null)
            artistNameText.color = textColor * 0.9f;

        if (descriptionText != null)
            descriptionText.color = textColor * 0.85f;

        if (priceText != null)
            priceText.color = accentColor;
    }

    public void Show(ArtworkData data)
    {
        currentArtwork = data;

        if (pieceNameText != null)
            pieceNameText.text = $"<b>{data.DisplayTitle}</b>";

        if (artistNameText != null)
            artistNameText.text = $"By {data.artistName}";

        if (descriptionText != null)
        {
            string description = string.IsNullOrEmpty(data.description) ? "No description provided yet." : data.description;
            descriptionText.text = description;
        }

        if (priceText != null)
            priceText.text = $"KES {data.price:F0}";

        var manager = GalleryDataManager.Instance;
        bool isBuyer = manager == null || manager.IsBuyer;

        if (buyNowButton != null)
            buyNowButton.gameObject.SetActive(isBuyer && data.isAvailable);

        if (chatButton != null)
            chatButton.gameObject.SetActive(isBuyer);

        gameObject.SetActive(true);
        PlayTransition(visible: true);
    }

    public void Hide()
    {
        currentArtwork = null;
        PlayTransition(visible: false);
    }

    private void PlayTransition(bool visible)
    {
        if (transitionRoutine != null)
        {
            StopCoroutine(transitionRoutine);
        }

        transitionRoutine = StartCoroutine(AnimatePopup(visible));
    }

    private System.Collections.IEnumerator AnimatePopup(bool visible)
    {
        float startAlpha = canvasGroup.alpha;
        float endAlpha = visible ? 1f : 0f;
        Vector3 startPos = transform.localPosition;
        Vector3 targetPos = initialPosition + (visible ? Vector3.zero : slideOffset);
        if (visible)
        {
            transform.localPosition = initialPosition + slideOffset;
        }

        float elapsed = 0f;
        while (elapsed < fadeDuration)
        {
            elapsed += Time.deltaTime;
            float t = Mathf.Clamp01(elapsed / fadeDuration);
            canvasGroup.alpha = Mathf.Lerp(startAlpha, endAlpha, t);
            transform.localPosition = Vector3.Lerp(transform.localPosition, visible ? initialPosition : initialPosition + slideOffset, t);
            yield return null;
        }

        canvasGroup.alpha = endAlpha;
        transform.localPosition = visible ? initialPosition : initialPosition + slideOffset;

        if (!visible)
        {
            gameObject.SetActive(false);
        }
    }

    private void OnBuyNow()
    {
        if (currentArtwork == null) return;
        AndroidUnityBridge.RequestPurchase(currentArtwork.artId);
    }

    private void OnChat()
    {
        if (currentArtwork == null)
            return;
        AndroidUnityBridge.RequestChat(currentArtwork.artId);
    }
}
