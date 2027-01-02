#include "aimcap.h"
#include <stdio.h>
#include <stdlib.h>
#include <windows.h>

#define BATCH 4096

static aim_sample samples[BATCH];

static HWND open_window(void) {
    HWND window = CreateWindowExW(WS_EX_TOPMOST, L"STATIC", L"Click, then move without stopping", WS_CAPTION | WS_VISIBLE | SS_NOTIFY | SS_CENTER | SS_CENTERIMAGE, 200, 200, 500, 200, NULL, NULL, GetModuleHandleW(NULL), NULL);
    SetForegroundWindow(window);
    return window;
}

static void pump(void) {
    MSG message;
    while (PeekMessageW(&message, NULL, 0, 0, PM_REMOVE)) {
        DispatchMessageW(&message);
    }
    Sleep(10);
}

int main(int argc, char **argv) {
    int seconds = (argc == 3 ? atoi(argv[1]) : 0);

    if (seconds <= 0) {
        fprintf(stderr, "Usage: %s <seconds> <fichier.bin>\n", argv[0]);
        return 1;
    }

    FILE *file = fopen(argv[2], "wb");
    if (file == NULL) {
        perror(argv[2]);
        return 1;
    }

    int64_t frequency = aimcap_qpc_frequency();
    fwrite("AIMP", 1, 4, file);
    fwrite(&frequency, sizeof(frequency), 1, file);

    HWND window = open_window();
    while (IsWindow(window) && GetForegroundWindow() != window) {
        pump();
    }

    if (aimcap_start() != 0) {
        fprintf(stderr, "aimcap_start failed\n");
        return 1;
    }

    int64_t start = aimcap_now();
    int total = 0;
    for (int second = 1; second <= seconds; second++) {
        int count = 0;
        while (aimcap_now() < start + second * frequency) {
            pump();
            int n = aimcap_read(samples, BATCH);
            fwrite(samples, sizeof(aim_sample), (size_t)n, file);
            count += n;
        }
        total += count;
        printf("%3d sec: %5d samples%s\n", second, count, GetForegroundWindow() == window ? "" : " (window lost focus)");
        fflush(stdout);
    }
    aimcap_stop();

    printf("Total : %d mesures, %llu perdues, %llu ignorees\n", total, (unsigned long long)aimcap_dropped(), (unsigned long long)aimcap_ignored());

    if (fclose(file) != 0) {
        perror(argv[2]);
        return 1;
    }

    return 0;

}