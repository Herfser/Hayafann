using System.Collections.Generic;
using UnityEngine;

[RequireComponent(typeof(Renderer))]
public class ArtworkHighlighter : MonoBehaviour
{
    [ColorUsage(true, true)] public Color highlightColor = new Color(0.408f, 0.196f, 0.659f, 1f);
    public float emissionIntensity = 2.5f;
    public float transitionSpeed = 8f;

    private readonly List<Material> _materials = new();
    private Color _originalEmission;
    private bool _isHighlighted;

    private void Awake()
    {
        var renderers = GetComponentsInChildren<Renderer>(true);
        foreach (var r in renderers)
        {
            _materials.AddRange(r.materials);
        }

        if (_materials.Count > 0 && _materials[0].HasProperty("_EmissionColor"))
        {
            _originalEmission = _materials[0].GetColor("_EmissionColor");
        }
        else
        {
            _originalEmission = Color.black;
        }
    }

    private void Update()
    {
        Color target = _isHighlighted ? highlightColor * emissionIntensity : _originalEmission;
        foreach (var mat in _materials)
        {
            if (!mat.HasProperty("_EmissionColor")) continue;
            Color current = mat.GetColor("_EmissionColor");
            Color next = Color.Lerp(current, target, Time.deltaTime * transitionSpeed);
            mat.SetColor("_EmissionColor", next);
        }
    }

    public void SetHighlight(bool state)
    {
        _isHighlighted = state;
    }
}

