#include <jni.h>
#include "tylo.h"

// Only scalar data and borrowed buffers cross the JNI boundary. Never
// retain editor contents, references to Java objects or a JNIEnv pointer.
#define JNI(name) Java_br_dita_BloodCore_##name

JNIEXPORT jint JNICALL JNI(shift)(JNIEnv *env, jclass type,
        jint state, jlong elapsed, jint timeout) {
    return tylo_shift(state, elapsed, timeout);
}

JNIEXPORT jboolean JNICALL JNI(period)(JNIEnv *env, jclass type, jboolean pair, jlong elapsed) {
    return tylo_period(pair, elapsed);
}

JNIEXPORT jint JNICALL JNI(cursor)(JNIEnv *env, jclass type, jfloat dx, jfloat dy,
        jint step, jint slop, jboolean moving) {
    return tylo_cursor(dx, dy, step, slop, moving);
}

JNIEXPORT jstring JNICALL JNI(accents)(JNIEnv *env, jclass type, jint code) {
    jchar out[4];
    int n = tylo_accents(code, out, 4);
    return n > 0 && n <= 4 ? (*env)->NewString(env, out, n) : NULL;
}

JNIEXPORT jstring JNICALL JNI(correct)(JNIEnv *env, jclass type, jstring input) {
    // Only short, lowercase Portuguese keys are candidates. Their UTF-8
    // encoding is the same in JNI modified UTF-8 and ordinary UTF-8.
    jchar out[16];
    const char *word = (*env)->GetStringUTFChars(env, input, NULL);
    if (!word) return NULL;
    int n = tylo_correct((const uint8_t *)word, (*env)->GetStringUTFLength(env, input), out, 16);
    (*env)->ReleaseStringUTFChars(env, input, word);
    return n > 0 && n <= 16 ? (*env)->NewString(env, out, n) : NULL;
}

JNIEXPORT jint JNICALL JNI(choose)(JNIEnv *env, jclass type, jint raw, jfloat dx, jfloat dy,
        jfloat cx, jfloat cy, jint level, jint mask, jboolean dedicated) {
    int key = tylo_choose(raw, dx, dy, cx, cy, level, mask, dedicated);
    return key >= 'a' && key <= 'z' ? key : key == 231 && dedicated ? key : raw;
}

JNIEXPORT jfloat JNICALL JNI(motion)(JNIEnv *env, jclass type, jfloat delta) {
    return tylo_motion(delta);
}

JNIEXPORT jfloat JNICALL JNI(adapt)(JNIEnv *env, jclass type, jfloat old, jfloat error) {
    return tylo_adapt(old, error);
}

JNIEXPORT jint JNICALL JNI(amplitude)(JNIEnv *env, jclass type, jint value, jboolean supported) {
    int amplitude = tylo_amplitude(value, supported);
    return amplitude == 0 ? -1 : amplitude;
}

JNIEXPORT jint JNICALL JNI(pulse)(JNIEnv *env, jclass type, jint speed, jint value, jboolean supported) {
    int ms = tylo_pulse(speed, value, supported);
    return ms > 0 ? ms : 22;
}
