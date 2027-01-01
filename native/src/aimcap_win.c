#define WIN32_LEAN_AND_MEAN
#include "aimcap.h"
#include "ring.h"
#include <windows.h>

static ring samples;
static _Atomic uint64_t ignored;

static HANDLE thread; // NULL = capture arrêtée
static HANDLE ready;
static HWND window;

static BOOL register_mouse(DWORD flags, HWND target) {
    RAWINPUTDEVICE mouse = {.usUsagePage = 0x01, .usUsage = 0x02, .dwFlags = flags, .hwndTarget = target,};
    return RegisterRawInputDevices(&mouse, 1, sizeof mouse);
}

static void on_input(int64_t qpc, HRAWINPUT handle) {
    RAWINPUT input;
    UINT size = sizeof input;
    if (GetRawInputData(handle, RID_INPUT, &input, &size, sizeof(RAWINPUTHEADER)) == (UINT)-1) {
        return;
    }

    const RAWMOUSE *mouse = &input.data.mouse;
    if (mouse->usFlags & MOUSE_MOVE_ABSOLUTE) {
        atomic_fetch_add_explicit(&ignored, 1, memory_order_relaxed);
        return;
    }

    aim_sample sample = {.qpc = qpc, .dx = mouse->lLastX, .dy = mouse->lLastY, .buttons = mouse->usButtonFlags, .flags = mouse->usFlags,};
    ring_push(&samples, &sample);
}


static LRESULT CALLBACK on_message(HWND hwnd, UINT message, WPARAM wparam, LPARAM lparam) {
    if (message == WM_INPUT) {
        on_input(aimcap_now(), (HRAWINPUT)lparam);
    } else if (message == WM_DESTROY) {
        PostQuitMessage(0);
    }
    return DefWindowProcW(hwnd, message, wparam, lparam); // libère aussi la mémoire de WM_INPUT
}

static DWORD WINAPI capture_thread(LPVOID param) {
    (void)param;
    WNDCLASSW class = {.lpfnWndProc = on_message, .hInstance = GetModuleHandleW(NULL), .lpszClassName = L"aimcap",};
    RegisterClassW(&class);

    // HWND_MESSAGE
    window = CreateWindowExW(0, class.lpszClassName, L"", 0, 0, 0, 0, 0, HWND_MESSAGE, NULL, class.hInstance, NULL);

    // RIDEV_INPUTSINK
    if (window != NULL && !register_mouse(RIDEV_INPUTSINK, window)) {
        DestroyWindow(window);
        window = NULL;
    }
    SetEvent(ready);

    if (window != NULL) {
        MSG message;
        while (GetMessageW(&message, NULL, 0, 0) > 0) { // dort jusqu'au prochain message
            DispatchMessageW(&message);
        }
        register_mouse(RIDEV_REMOVE, NULL);
    }
    UnregisterClassW(class.lpszClassName, class.hInstance);
    return 0;
}

int aimcap_start(void) {
    if (thread != NULL) {
        return 0;
    }
    ring_init(&samples);
    atomic_store_explicit(&ignored, 0, memory_order_relaxed);
    window = NULL;

    ready = CreateEventW(NULL, TRUE, FALSE, NULL);
    if (ready == NULL) {
        return -1;
    }

    thread = CreateThread(NULL, 0, capture_thread, NULL, 0, NULL);
    if (thread != NULL) {
        SetThreadPriority(thread, THREAD_PRIORITY_HIGHEST);
        WaitForSingleObject(ready, INFINITE);
    }
    CloseHandle(ready);

    if (window == NULL) {
        aimcap_stop();
        return -1;
    }
    return 0;
}

void aimcap_stop(void) {
    if (thread == NULL) {
        return;
    }
    if (window != NULL) {
        PostMessageW(window, WM_CLOSE, 0, 0); // ferme la fenêtre, ce qui termine le thread
    }
    WaitForSingleObject(thread, INFINITE);
    CloseHandle(thread);
    thread = NULL;
}

int aimcap_read(aim_sample *out, int max) {
    return max > 0 ? (int)ring_pop_many(&samples, out, (size_t)max) : 0;
}

int64_t aimcap_now(void) {
    LARGE_INTEGER now;
    QueryPerformanceCounter(&now);
    return now.QuadPart;
}

int64_t aimcap_qpc_frequency(void) {
    LARGE_INTEGER frequency;
    QueryPerformanceFrequency(&frequency);
    return frequency.QuadPart;
}

uint64_t aimcap_dropped(void) {
    return ring_dropped(&samples);
}

uint64_t aimcap_ignored(void) {
    return atomic_load_explicit(&ignored, memory_order_relaxed);
}