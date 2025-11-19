using System;
using System.Collections.Generic;
using UnityEngine;

public class GalleryDataManager : MonoBehaviour
{
    public static GalleryDataManager Instance { get; private set; }

    [Header("Fallback Content")]
    [Tooltip("If true, the gallery will auto-populate with tasteful dummy art when Android has not supplied real data yet.")]
    public bool autoGenerateFallback = true;
    public ArtworkData[] fallbackArtworks;

    private readonly Dictionary<string, ArtworkData> _artByUnityId = new Dictionary<string, ArtworkData>(StringComparer.OrdinalIgnoreCase);
    private readonly Dictionary<string, ArtworkData> _artByArtId = new Dictionary<string, ArtworkData>(StringComparer.OrdinalIgnoreCase);
    private GalleryPayload _payload;

    public bool IsBuyer => string.Equals(_payload?.role, "Buyer", StringComparison.OrdinalIgnoreCase);
    public string CurrentRole => _payload?.role;
    public string CurrentUserId => _payload?.userId;

    private void Awake()
    {
        if (Instance != null && Instance != this)
        {
            Destroy(gameObject);
            return;
        }

        Instance = this;
        DontDestroyOnLoad(gameObject);
    }

    private void Start()
    {
        if (_payload == null && autoGenerateFallback)
        {
            LoadFallbackData();
        }
    }

    public void InitFromJson(string json)
    {
        if (string.IsNullOrEmpty(json))
        {
            Debug.LogWarning("GalleryDataManager received empty JSON payload.");
            return;
        }

        try
        {
            var payload = JsonUtility.FromJson<GalleryPayload>(json);
            if (payload?.art == null || payload.art.Length == 0)
            {
                Debug.LogWarning("GalleryDataManager payload has no art data.");
                return;
            }

            ApplyPayload(payload);
        }
        catch (Exception ex)
        {
            Debug.LogError($"Failed to parse gallery payload: {ex}");
        }
    }

    public ArtworkData GetArtwork(string unityObjectId)
    {
        if (string.IsNullOrEmpty(unityObjectId))
        {
            return null;
        }

        if (_artByUnityId.TryGetValue(unityObjectId, out var art))
        {
            return art;
        }

        if (_artByArtId.TryGetValue(unityObjectId, out art))
        {
            return art;
        }

        return null;
    }

    private void ApplyPayload(GalleryPayload payload)
    {
        _payload = payload;
        _artByUnityId.Clear();
        _artByArtId.Clear();

        foreach (var art in payload.art)
        {
            if (art == null) continue;

            if (string.IsNullOrEmpty(art.artId))
                art.artId = Guid.NewGuid().ToString();

            if (string.IsNullOrEmpty(art.unityObjectId))
                art.unityObjectId = art.artId;

            if (string.IsNullOrEmpty(art.pieceName))
                art.pieceName = art.title;

            _artByUnityId[art.unityObjectId] = art;
            _artByArtId[art.artId] = art;
        }

        Debug.Log($"[GalleryDataManager] Loaded {_artByUnityId.Count} art entries for role {_payload.role}.");
    }

    private void LoadFallbackData()
    {
        ArtworkData[] dataSource = fallbackArtworks != null && fallbackArtworks.Length > 0
            ? fallbackArtworks
            : BuildDefaultShowcase();

        var payload = new GalleryPayload
        {
            role = "Buyer",
            userId = "guest",
            art = dataSource
        };

        ApplyPayload(payload);
    }

    private ArtworkData[] BuildDefaultShowcase()
    {
        return new[]
        {
            new ArtworkData
            {
                artId = "demo-aurora",
                artistId = "demo-artist",
                artistName = "Aurora K.",
                title = "Whispers of Royalty",
                description = "A modern take on regal hues layered over brushed concrete textures.",
                price = 68000,
                unityObjectId = "Artwork_A",
                isAvailable = true
            },
            new ArtworkData
            {
                artId = "demo-nyota",
                artistId = "demo-artist",
                artistName = "Nyota Collective",
                title = "Midnight Tapestry",
                description = "Glass mosaic reflecting Nairobi's skyline at dusk.",
                price = 52000,
                unityObjectId = "Artwork_B",
                isAvailable = true
            },
            new ArtworkData
            {
                artId = "demo-silk",
                artistId = "demo-artist",
                artistName = "Maison Silk",
                title = "Crescent Reverie",
                description = "Minimal curves dressed in royal purple gradients for a calming focus.",
                price = 41000,
                unityObjectId = "Artwork_C",
                isAvailable = true
            },
            new ArtworkData
            {
                artId = "demo-gilded",
                artistId = "demo-artist",
                artistName = "Atelier Gilded",
                title = "Embers & Velvet",
                description = "A textured pairing of deep violets and copper leaf meant for statement walls.",
                price = 73500,
                unityObjectId = "Artwork_D",
                isAvailable = true
            }
        };
    }
}

