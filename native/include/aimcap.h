#ifndef AIMCAP_H
#define AIMCAP_H

#include <stdint.h>

// Un mouvement ou un clic de la souris (24 octets)
typedef struct {
    int64_t qpc; // heure de réception
    int32_t dx, dy; // counts bruts : dx > 0 = droite, dy > 0 = bas
    uint32_t buttons; // appuis et relâchements
    uint32_t flags; // mouvement relatif ou absolu
} aim_sample;

#endif