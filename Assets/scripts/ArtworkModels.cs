using System;
using UnityEngine;

[Serializable]
public class ArtworkData
{
    public string artId;
    public string artistId;
    public string artistName;
    public string pieceName;
    public string title;
    public float price;
    [TextArea]
    public string description;
    public string artistEmail;
    public string unityObjectId;
    public string imageUrl;
    public bool isAvailable = true;

    public string DisplayTitle => !string.IsNullOrEmpty(title) ? title : pieceName;
}

[Serializable]
public class GalleryPayload
{
    public string role;
    public string userId;
    public ArtworkData[] art;
}

