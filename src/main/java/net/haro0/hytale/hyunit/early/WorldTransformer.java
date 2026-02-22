package net.haro0.hytale.hyunit.early;

import com.hypixel.hytale.plugin.early.ClassTransformer;
import lombok.SneakyThrows;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Injects an instance tick-enable flag and a setter into World, and guards tick().
 *
 * The original tick(float) body is moved to hyunitTick(float). The new tick(float)
 * checks hyunitTickEnabled before calling hyunitTick(float).
 */
public class WorldTransformer implements ClassTransformer {
    private static final String TARGET_CLASS = "com.hypixel.hytale.server.core.universe.world.World";
    private static final String TARGET_INTERNAL = "com/hypixel/hytale/server/core/universe/world/World";
    private static final String FIELD_NAME = "hyunitTickEnabled";
    private static final String FIELD_DESC = "Z";
    private static final String IGNORE_PAUSE_FIELD = "ignorePause";
    private static final String IGNORE_PAUSE_DESC = "Z";
    private static final String SETTER_NAME = "hyunitSetTickEnabled";
    private static final String SETTER_DESC = "(Z)V";
    private static final String IGNORE_PAUSE_SETTER = "setIgnorePause";
    private static final String HYUNIT_TICK_NAME = "hyunitTick";
    private static final String TICK_DESC = "(F)V";
    private static final String SHOULD_TICK_METHOD = "hyunitShouldTick";
    private static final String SHOULD_TICK_DESC = "()Z";

    @Override
    public int priority() {
        return 1000;
    }

    @SneakyThrows
    @Override
    public @Nullable byte[] transform(@Nonnull String name, @Nonnull String internalName, @Nonnull byte[] classBytes) {
        if (!TARGET_CLASS.equals(name) && !TARGET_INTERNAL.equals(internalName)) {
            return null;
        }

        ClassReader reader = new ClassReader(classBytes);
        ClassWriter writer = new ClassWriter(reader, ClassWriter.COMPUTE_FRAMES | ClassWriter.COMPUTE_MAXS);

        ClassVisitor visitor = new ClassVisitor(Opcodes.ASM9, writer) {
            private boolean hasFlagField;
            private boolean hasIgnorePauseField;
            private boolean hasSetter;
            private boolean hasIgnorePauseSetter;
            private boolean hasHyunitTick;
            private boolean renamedTick;

            @Override
            public FieldVisitor visitField(int access, String fieldName, String descriptor, String signature, Object value) {
                if (FIELD_NAME.equals(fieldName) && FIELD_DESC.equals(descriptor)) {
                    hasFlagField = true;
                }
                if (IGNORE_PAUSE_FIELD.equals(fieldName) && IGNORE_PAUSE_DESC.equals(descriptor)) {
                    hasIgnorePauseField = true;
                }
                return super.visitField(access, fieldName, descriptor, signature, value);
            }

            @Override
            public MethodVisitor visitMethod(int access, String methodName, String descriptor, String signature, String[] exceptions) {
                if (SETTER_NAME.equals(methodName) && SETTER_DESC.equals(descriptor)) {
                    hasSetter = true;
                }
                if (IGNORE_PAUSE_SETTER.equals(methodName) && SETTER_DESC.equals(descriptor)) {
                    hasIgnorePauseSetter = true;
                }
                if (HYUNIT_TICK_NAME.equals(methodName) && TICK_DESC.equals(descriptor)) {
                    hasHyunitTick = true;
                }

                // Rename original tick(float) -> hyunitTick(float) and inject ignorePause checks
                if ("tick".equals(methodName) && TICK_DESC.equals(descriptor)) {
                    renamedTick = true;
                    MethodVisitor baseMv = super.visitMethod(Opcodes.ACC_PUBLIC, HYUNIT_TICK_NAME, descriptor, signature, exceptions);

                    // Wrap the method visitor to replace isPaused field reads with a call to hyunitShouldTick()
                    return new MethodVisitor(Opcodes.ASM9, baseMv) {
                        @Override
                        public void visitFieldInsn(int opcode, String owner, String name, String desc) {
                            // When we see a GETFIELD for isPaused, replace it with !hyunitShouldTick()
                            if (opcode == Opcodes.GETFIELD && "isPaused".equals(name) && TARGET_INTERNAL.equals(owner)) {
                                // Stack at this point: [..., objref]
                                // We need to replace it with a call to hyunitShouldTick() and negate the result
                                // Stack: [..., objref]
                                mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, TARGET_INTERNAL, SHOULD_TICK_METHOD, SHOULD_TICK_DESC, false);
                                // Stack: [..., shouldTick_result]
                                // Negate it: if true (1), make false (0); if false (0), make true (1)
                                org.objectweb.asm.Label isFalse = new org.objectweb.asm.Label();
                                org.objectweb.asm.Label end = new org.objectweb.asm.Label();
                                mv.visitJumpInsn(Opcodes.IFEQ, isFalse); // if shouldTick is false
                                // shouldTick is true, push false (0)
                                mv.visitInsn(Opcodes.ICONST_0);
                                mv.visitJumpInsn(Opcodes.GOTO, end);
                                // shouldTick is false, push true (1)
                                mv.visitLabel(isFalse);
                                mv.visitInsn(Opcodes.ICONST_1);
                                mv.visitLabel(end);
                                // Stack: [..., negated_result]
                                return;
                            }

                            // Not isPaused field, pass through
                            super.visitFieldInsn(opcode, owner, name, desc);
                        }
                    };
                }

                MethodVisitor mv = super.visitMethod(access, methodName, descriptor, signature, exceptions);
                if ("<init>".equals(methodName)) {
                    return new org.objectweb.asm.commons.AdviceAdapter(Opcodes.ASM9, mv, access, methodName, descriptor) {
                        @Override
                        protected void onMethodExit(int opcode) {
                            // this.hyunitTickEnabled = true;
                            mv.visitVarInsn(Opcodes.ALOAD, 0);
                            mv.visitInsn(Opcodes.ICONST_1);
                            mv.visitFieldInsn(Opcodes.PUTFIELD, TARGET_INTERNAL, FIELD_NAME, FIELD_DESC);
                        }
                    };
                }

                return mv;
            }

            @Override
            public void visitEnd() {
                if (!hasFlagField) {
                    FieldVisitor fv = super.visitField(Opcodes.ACC_PRIVATE | Opcodes.ACC_VOLATILE, FIELD_NAME, FIELD_DESC, null, null);
                    if (fv != null) {
                        fv.visitEnd();
                    }
                }

                if (!hasIgnorePauseField) {
                    FieldVisitor fv = super.visitField(Opcodes.ACC_PRIVATE | Opcodes.ACC_VOLATILE, IGNORE_PAUSE_FIELD, IGNORE_PAUSE_DESC, null, null);
                    if (fv != null) {
                        fv.visitEnd();
                    }
                }

                if (!hasSetter) {
                    MethodVisitor mv = super.visitMethod(Opcodes.ACC_PUBLIC, SETTER_NAME, SETTER_DESC, null, null);
                    mv.visitCode();
                    mv.visitVarInsn(Opcodes.ALOAD, 0);
                    mv.visitVarInsn(Opcodes.ILOAD, 1);
                    mv.visitFieldInsn(Opcodes.PUTFIELD, TARGET_INTERNAL, FIELD_NAME, FIELD_DESC);
                    mv.visitInsn(Opcodes.RETURN);
                    mv.visitMaxs(2, 2);
                    mv.visitEnd();
                }

                if (!hasIgnorePauseSetter) {
                    MethodVisitor mv = super.visitMethod(Opcodes.ACC_PUBLIC, IGNORE_PAUSE_SETTER, SETTER_DESC, null, null);
                    mv.visitCode();
                    mv.visitVarInsn(Opcodes.ALOAD, 0);
                    mv.visitVarInsn(Opcodes.ILOAD, 1);
                    mv.visitFieldInsn(Opcodes.PUTFIELD, TARGET_INTERNAL, IGNORE_PAUSE_FIELD, IGNORE_PAUSE_DESC);
                    mv.visitInsn(Opcodes.RETURN);
                    mv.visitMaxs(2, 2);
                    mv.visitEnd();
                }

                // Add new tick(float) wrapper if we renamed the original
                if (renamedTick) {
                    MethodVisitor mv = super.visitMethod(Opcodes.ACC_PROTECTED, "tick", TICK_DESC, null, null);
                    mv.visitCode();
                    // if (!this.hyunitTickEnabled) return;
                    mv.visitVarInsn(Opcodes.ALOAD, 0);
                    mv.visitFieldInsn(Opcodes.GETFIELD, TARGET_INTERNAL, FIELD_NAME, FIELD_DESC);
                    org.objectweb.asm.Label proceed = new org.objectweb.asm.Label();
                    mv.visitJumpInsn(Opcodes.IFNE, proceed);
                    mv.visitInsn(Opcodes.RETURN);
                    mv.visitLabel(proceed);
                    // this.hyunitTick(dt)
                    mv.visitVarInsn(Opcodes.ALOAD, 0);
                    mv.visitVarInsn(Opcodes.FLOAD, 1);
                    mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, TARGET_INTERNAL, HYUNIT_TICK_NAME, TICK_DESC, false);
                    mv.visitInsn(Opcodes.RETURN);
                    mv.visitMaxs(2, 2);
                    mv.visitEnd();
                } else if (!hasHyunitTick) {
                    // Defensive: if tick wasn't found, still add a no-op hyunitTick to satisfy calls.
                    MethodVisitor mv = super.visitMethod(Opcodes.ACC_PUBLIC, HYUNIT_TICK_NAME, TICK_DESC, null, null);
                    mv.visitCode();
                    mv.visitInsn(Opcodes.RETURN);
                    mv.visitMaxs(0, 2);
                    mv.visitEnd();
                }

                // Add the hyunitShouldTick() helper method
                MethodVisitor shouldTickMv = super.visitMethod(Opcodes.ACC_PRIVATE, SHOULD_TICK_METHOD, SHOULD_TICK_DESC, null, null);
                shouldTickMv.visitCode();
                // Load this.ignorePause
                shouldTickMv.visitVarInsn(Opcodes.ALOAD, 0);
                shouldTickMv.visitFieldInsn(Opcodes.GETFIELD, TARGET_INTERNAL, IGNORE_PAUSE_FIELD, IGNORE_PAUSE_DESC);

                org.objectweb.asm.Label checkIsPaused = new org.objectweb.asm.Label();

                // if (!ignorePause) go check isPaused
                shouldTickMv.visitJumpInsn(Opcodes.IFEQ, checkIsPaused);

                // ignorePause is true, return true (1)
                shouldTickMv.visitInsn(Opcodes.ICONST_1);
                shouldTickMv.visitInsn(Opcodes.IRETURN);

                // checkIsPaused: check !isPaused
                shouldTickMv.visitLabel(checkIsPaused);
                shouldTickMv.visitVarInsn(Opcodes.ALOAD, 0);
                shouldTickMv.visitFieldInsn(Opcodes.GETFIELD, TARGET_INTERNAL, "isPaused", IGNORE_PAUSE_DESC);
                // if isPaused is false (0), return true, else return false
                org.objectweb.asm.Label returnTrue = new org.objectweb.asm.Label();
                shouldTickMv.visitJumpInsn(Opcodes.IFEQ, returnTrue);

                // isPaused is true, return false (0)
                shouldTickMv.visitInsn(Opcodes.ICONST_0);
                shouldTickMv.visitInsn(Opcodes.IRETURN);

                // returnTrue: return true (1)
                shouldTickMv.visitLabel(returnTrue);
                shouldTickMv.visitInsn(Opcodes.ICONST_1);
                shouldTickMv.visitInsn(Opcodes.IRETURN);
                shouldTickMv.visitMaxs(2, 1);
                shouldTickMv.visitEnd();

                super.visitEnd();
            }
        };

        reader.accept(visitor, ClassReader.SKIP_FRAMES);
        var arry = writer.toByteArray();

        return arry;
    }
}
