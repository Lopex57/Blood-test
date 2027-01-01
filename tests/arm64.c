// Smoke test the same Android archive as the APK, statically linked with
// Bionic. This checks ARM64 code generation independently of desktop JNI.
#include <assert.h>
#include <stdio.h>
#include "tylo.h"

int main(void) {
    assert(tylo_shift(0, -1, 300) == 1);
    assert(tylo_shift(1, 295, 300) == 2);
    assert(tylo_shift(2, -1, 300) == 0);
    assert(tylo_choose('a', 0.525f, 0, 1, 1, 2, 0, true) == 's');
    assert(tylo_choose('s', -0.48f, 0, 1, 1, 1, 1, true) == 'a');
    assert(tylo_motion(0.8f) > 0.1f);
    assert(tylo_adapt(0, 0.4f) < 0.05f);
    assert(tylo_period(true, 450) && !tylo_period(true, 451));
    assert(tylo_cursor(-30, 1, 14, 4, false) == -2);
    assert(tylo_amplitude(2, true) == 140);
    assert(tylo_pulse(0, 4, false) == 48);
    uint16_t out[16];
    assert(tylo_accents('c', out, 16) == 1 && out[0] == 231);
    const uint8_t input[] = "nãp";
    for (int i = 0; i < 1000; ++i) {
        assert(tylo_correct(input, sizeof(input)-1, out, 16) == 3);
        assert(out[0] == 'n' && out[1] == 227 && out[2] == 'o');
        assert(blood_last_trap_code() == 0);
    }
    puts("Android ARM64 OK");
    return 0;
}
