using UnityEngine;

public class BackgroundMusicController : MonoBehaviour
{
    private static BackgroundMusicController _instance;

    [SerializeField] private string resourcePath = "Audio/Background sound";
    [SerializeField, Range(0f, 1f)] private float volume = 0.35f;
    [SerializeField] private bool loop = true;

    private AudioSource _audioSource;

    [RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.AfterSceneLoad)]
    private static void EnsurePlayer()
    {
        if (_instance == null)
        {
            var go = new GameObject("BackgroundMusic");
            go.AddComponent<BackgroundMusicController>();
        }
    }

    private void Awake()
    {
        if (_instance != null && _instance != this)
        {
            Destroy(gameObject);
            return;
        }

        _instance = this;
        DontDestroyOnLoad(gameObject);

        _audioSource = gameObject.AddComponent<AudioSource>();
        _audioSource.loop = loop;
        _audioSource.volume = volume;

        var clip = Resources.Load<AudioClip>(resourcePath);
        if (clip == null)
        {
            Debug.LogWarning($"BackgroundMusicController could not find clip at Resources/{resourcePath}");
            return;
        }

        _audioSource.clip = clip;
        _audioSource.Play();
    }
}

