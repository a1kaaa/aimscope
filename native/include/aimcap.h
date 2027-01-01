#ifndef AIMCAP_H
#define AIMCAP_H

#include <stdint.h>

#ifndef AIMCAP_API
#define AIMCAP_API
#endif

// Un mouvement ou un clic de la souris (24 octets)
typedef struct {
    int64_t qpc; // heure de réception
    int32_t dx, dy; // counts bruts : dx > 0 = droite, dy > 0 = bas
    uint32_t buttons; // appuis et relâchements
    uint32_t flags; // mouvement relatif ou absolu
} aim_sample;

AIMCAP_API int aimcap_start(void); // 0 si ok
AIMCAP_API void aimcap_stop(void);

AIMCAP_API int aimcap_read(aim_sample *out, int max);

// Secondes = now / frequency
AIMCAP_API int64_t aimcap_now(void);
AIMCAP_API int64_t aimcap_qpc_frequency(void);

AIMCAP_API uint64_t aimcap_dropped(void);
AIMCAP_API uint64_t aimcap_ignored(void);

#endif