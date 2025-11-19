using UnityEngine;

public class usermovement : MonoBehaviour
{
    [Header("Ground Movement")]
    public float maxSpeed = 4.5f;
    public float acceleration = 8f;
    public float deceleration = 10f;
    public float gravity = -18f;

    [Header("Touch Controls")]
    public float touchSensitivity = 2.2f;

    [Header("Head Bobbing")]
    public Transform cameraPivot;
    public float bobFrequency = 4f;
    public float bobAmplitude = 0.02f;

    private CharacterController controller;
    private Vector2 smoothedInput;
    private Vector2 inputVelocity;
    private float verticalVelocity;
    private float bobTimer;
    private Vector3 cameraStartLocalPos;

#if UNITY_ANDROID || UNITY_IOS
    private int movementFingerId = -1;
    private Vector2 movementStart;
    private Vector2 movementDelta;
#endif

    private void Start()
    {
        controller = GetComponent<CharacterController>();
        if (cameraPivot != null)
        {
            cameraStartLocalPos = cameraPivot.localPosition;
        }
    }

    private void Update()
    {
        Vector2 targetInput = new Vector2(Input.GetAxisRaw("Horizontal"), Input.GetAxisRaw("Vertical"));

#if UNITY_ANDROID || UNITY_IOS
        UpdateTouchMovement();
        if (movementFingerId != -1)
        {
            targetInput = movementDelta;
        }
#endif

        targetInput = Vector2.ClampMagnitude(targetInput, 1f);
        float smoothTime = targetInput.sqrMagnitude > smoothedInput.sqrMagnitude ? 1f / acceleration : 1f / deceleration;
        smoothedInput = Vector2.SmoothDamp(smoothedInput, targetInput, ref inputVelocity, smoothTime);

        Vector3 horizontalMove = (transform.right * smoothedInput.x + transform.forward * smoothedInput.y) * maxSpeed;

        if (controller.isGrounded)
        {
            verticalVelocity = -2f;
            bobTimer += Time.deltaTime * horizontalMove.magnitude;
        }
        else
        {
            verticalVelocity += gravity * Time.deltaTime;
        }

        Vector3 move = horizontalMove;
        move.y = verticalVelocity;
        controller.Move(move * Time.deltaTime);

        ApplyHeadBob(horizontalMove);
    }

    private void ApplyHeadBob(Vector3 horizontalMove)
    {
        if (cameraPivot == null) return;
        float speed = new Vector2(horizontalMove.x, horizontalMove.z).magnitude;
        if (speed <= 0.05f)
        {
            bobTimer = Mathf.Lerp(bobTimer, 0f, Time.deltaTime * 5f);
        }

        float bobOffset = Mathf.Sin(bobTimer * bobFrequency) * bobAmplitude * Mathf.Clamp01(speed);
        cameraPivot.localPosition = cameraStartLocalPos + new Vector3(0f, bobOffset, 0f);
    }

#if UNITY_ANDROID || UNITY_IOS
    private void UpdateTouchMovement()
    {
        foreach (var touch in Input.touches)
        {
            if (touch.phase == TouchPhase.Began && touch.position.x < Screen.width * 0.5f)
            {
                movementFingerId = touch.fingerId;
                movementStart = touch.position;
                movementDelta = Vector2.zero;
            }

            if (touch.fingerId == movementFingerId)
            {
                if (touch.phase == TouchPhase.Moved || touch.phase == TouchPhase.Stationary)
                {
                    Vector2 delta = (touch.position - movementStart) / (Screen.width * 0.25f);
                    delta *= touchSensitivity;
                    movementDelta = Vector2.ClampMagnitude(delta, 1f);
                }
                else if (touch.phase == TouchPhase.Ended || touch.phase == TouchPhase.Canceled)
                {
                    movementFingerId = -1;
                    movementDelta = Vector2.zero;
                }
            }
        }
    }
#endif
}

