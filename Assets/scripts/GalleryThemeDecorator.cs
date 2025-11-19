using UnityEngine;

public class GalleryThemeDecorator : MonoBehaviour
{
    public Camera targetCamera;
    public Light keyLight;
    public Material[] accentMaterials;

    [Header("Palette")]
    [ColorUsage(true, true)] public Color royalPurple = new Color(0.17f, 0.07f, 0.27f);
    public Color velvetShadow = new Color(0.08f, 0.03f, 0.12f);
    public Color accentGlow = new Color(0.98f, 0.75f, 0.39f);

    private void Awake()
    {
        if (targetCamera == null)
        {
            targetCamera = Camera.main;
        }

        ApplyPalette();
    }

    private void ApplyPalette()
    {
        if (targetCamera != null)
        {
            targetCamera.backgroundColor = velvetShadow;
        }

        if (keyLight != null)
        {
            keyLight.color = accentGlow;
        }

        if (accentMaterials != null)
        {
            foreach (var mat in accentMaterials)
            {
                if (mat == null) continue;
                if (mat.HasProperty("_BaseColor"))
                {
                    mat.SetColor("_BaseColor", royalPurple);
                }
                else if (mat.HasProperty("_Color"))
                {
                    mat.SetColor("_Color", royalPurple);
                }
            }
        }

        RenderSettings.ambientLight = royalPurple * 0.35f;
        RenderSettings.fogColor = velvetShadow;
    }
}

