using UnityEngine;

public class mousemovement : MonoBehaviour
{
    public float mouseSensitivity = 120f;
    public Transform playerBody;
    public float lookSmoothTime = 0.08f;
    public float swayAmount = 0.02f;
    public float swaySmoothness = 6f;

    private float xRotation = 0f;
    private Vector2 smoothedLook;
    private Vector2 lookVelocity;
    private Vector3 initialLocalPos;
#if UNITY_ANDROID || UNITY_IOS
    public float touchLookSensitivity = 0.6f;
    private int lookFingerId = -1;
    private Vector2 previousLookPosition;
#endif

    void Start()
    {
        initialLocalPos = transform.localPosition;
#if !(UNITY_ANDROID || UNITY_IOS)
        Cursor.lockState = CursorLockMode.Locked;
#endif
    }

    void Update()
    {
        float mouseX = Input.GetAxis("Mouse X");
        float mouseY = Input.GetAxis("Mouse Y");

#if UNITY_ANDROID || UNITY_IOS
        Vector2 touchDelta = GetTouchLookDelta();
        mouseX += touchDelta.x;
        mouseY += touchDelta.y;
#endif

        Vector2 targetLook = new Vector2(mouseX, mouseY) * mouseSensitivity * Time.deltaTime;
        smoothedLook = Vector2.SmoothDamp(smoothedLook, targetLook, ref lookVelocity, lookSmoothTime);

        xRotation -= smoothedLook.y;
        xRotation = Mathf.Clamp(xRotation, -90f, 90f);

        transform.localRotation = Quaternion.Euler(xRotation, 0f, 0f);
        playerBody.Rotate(Vector3.up * smoothedLook.x);

        ApplyCameraSway(smoothedLook);
    }

#if UNITY_ANDROID || UNITY_IOS
    private Vector2 GetTouchLookDelta()
    {
        Vector2 delta = Vector2.zero;

        foreach (var touch in Input.touches)
        {
            if (touch.phase == TouchPhase.Began && touch.position.x >= Screen.width * 0.5f)
            {
                lookFingerId = touch.fingerId;
                previousLookPosition = touch.position;
            }

            if (touch.fingerId == lookFingerId)
            {
                if (touch.phase == TouchPhase.Moved || touch.phase == TouchPhase.Stationary)
                {
                    Vector2 difference = (touch.position - previousLookPosition) / Screen.width;
                    previousLookPosition = touch.position;
                    delta = difference * touchLookSensitivity;
                }
                else if (touch.phase == TouchPhase.Ended || touch.phase == TouchPhase.Canceled)
                {
                    lookFingerId = -1;
                }
            }
        }

        return delta;
    }
#endif

    private void ApplyCameraSway(Vector2 lookDelta)
    {
        Vector3 targetPos = initialLocalPos + new Vector3(-lookDelta.x, -lookDelta.y, 0f) * swayAmount;
        transform.localPosition = Vector3.Lerp(transform.localPosition, targetPos, Time.deltaTime * swaySmoothness);
    }
}
