#include "ring.h"

#define MASK (RING_CAPACITY - 1)

void ring_init(ring *r) {
    atomic_init(&r->head, 0);
    atomic_init(&r->tail, 0);
    atomic_init(&r->dropped, 0);
}

bool ring_push(ring *r, const aim_sample *sample) {
    size_t head = atomic_load_explicit(&r->head, memory_order_relaxed);
    size_t tail = atomic_load_explicit(&r->tail, memory_order_acquire);

    if (head - tail == RING_CAPACITY) {
        atomic_fetch_add_explicit(&r->dropped, 1, memory_order_relaxed);
        return false;
    }

    r->data[head & MASK] = *sample;
    atomic_store_explicit(&r->head, head + 1, memory_order_release); // la case est remplie avant d'être annoncée
    return true;
}

size_t ring_pop_many(ring *r, aim_sample *out, size_t max) {
    size_t tail = atomic_load_explicit(&r->tail, memory_order_relaxed);
    size_t head = atomic_load_explicit(&r->head, memory_order_acquire);

    size_t count = head - tail;
    if (count > max) {
        count = max;
    }
    for (size_t i = 0; i < count; i++) {
        out[i] = r->data[(tail + i) & MASK];
    }

    atomic_store_explicit(&r->tail, tail + count, memory_order_release);
    return count;
}

uint64_t ring_dropped(ring *r) {
    return atomic_load_explicit(&r->dropped, memory_order_relaxed);
}