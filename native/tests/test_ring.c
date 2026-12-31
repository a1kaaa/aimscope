#undef NDEBUG
#include "ring.h"
#include <assert.h>
#include <pthread.h>
#include <sched.h>
#include <stdio.h>

#define TOTAL 10000000 // échantillons échangés entre les deux threads

static ring r;
static aim_sample out[RING_CAPACITY];

static bool push(int64_t number) {
    aim_sample sample = {.qpc = number};
    return ring_push(&r, &sample);
}

static void test_ordre(void) {
    ring_init(&r);
    assert(ring_pop_many(&r, out, 10) == 0);

    for (int i = 0; i < 10; i++) {
        assert(push(i));
    }
    assert(ring_pop_many(&r, out, 4) == 4);
    assert(out[0].qpc == 0 && out[3].qpc == 3);
    assert(ring_pop_many(&r, out, 100) == 6);
    assert(out[0].qpc == 4 && out[5].qpc == 9);
}

static void test_plein(void) {
    ring_init(&r);
    for (int i = 0; i < RING_CAPACITY; i++) {
        assert(push(i));
    }
    assert(!push(-1)); // plus de place
    assert(ring_dropped(&r) == 1);

    assert(ring_pop_many(&r, out, 1) == 1); // une case se libère
    assert(out[0].qpc == 0); // et rien n'a été écrasé
    assert(push(RING_CAPACITY));
}

static void test_retour_au_debut(void) {
    ring_init(&r);
    int64_t written = 0;
    int64_t read = 0;
    while (read < 3 * RING_CAPACITY) { // trois tours complets, par paquets de 1 000
        for (int i = 0; i < 1000; i++) {
            assert(push(written++));
        }
        assert(ring_pop_many(&r, out, 1000) == 1000);
        for (int i = 0; i < 1000; i++) {
            assert(out[i].qpc == read++);
        }
    }
    assert(ring_dropped(&r) == 0);
}

static void *producteur(void *arg) {
    (void)arg;
    for (int64_t i = 0; i < TOTAL; i++) {
        while (!push(i)) { // plein : on laisse le lecteur avancer
            sched_yield();
        }
    }
    return NULL;
}

static void attendre_plein(void) {
    uint64_t before = ring_dropped(&r);
    while (ring_dropped(&r) == before) {
        sched_yield();
    }
}

static void test_deux_threads(bool lent) {
    ring_init(&r);
    pthread_t thread;
    assert(pthread_create(&thread, NULL, producteur, NULL) == 0);

    int64_t expected = 0;
    while (expected < TOTAL) {
        if (lent && expected < TOTAL - RING_CAPACITY) { // à la fin, il ne se remplit plus
            attendre_plein();
        }
        size_t count = ring_pop_many(&r, out, 4096);
        for (size_t i = 0; i < count; i++) {
            assert(out[i].qpc == expected++); // aucun manquant, aucun en double
        }
    }
    pthread_join(thread, NULL);
}

int main(void) {
    test_ordre();
    test_plein();
    test_retour_au_debut();
    test_deux_threads(false);
    test_deux_threads(true);
    printf("ring : 5 tests OK\n");
    return 0;
}