#ifndef RING_H
#define RING_H

#include "aimcap.h"
#include <stdatomic.h>
#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#define RING_CAPACITY 65536 // 65s de souris à 1 000Hz

// Sans verrou : un seul thread écrit (la capture), un seul lit (le jeu)
typedef struct {
    aim_sample data[RING_CAPACITY];
    _Atomic size_t head; // nombre d'échantillons écrits
    _Atomic size_t tail; // nombre d'échantillons lus
    _Atomic uint64_t dropped; // nombre d'échantillons perdus, tampon plein
} ring;

void ring_init(ring *r);

bool ring_push(ring *r, const aim_sample *sample);

size_t ring_pop_many(ring *r, aim_sample *out, size_t max);

uint64_t ring_dropped(ring *r);

#endif