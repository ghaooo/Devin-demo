/*
 * Copyright 2002-2013 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springframework.samples.petclinic.util;

import org.aspectj.lang.ProceedingJoinPoint;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

/**
 * Test class for {@link CallMonitoringAspect}
 */
class CallMonitoringAspectTests {

    private CallMonitoringAspect aspect;

    private ProceedingJoinPoint joinPoint;

    @BeforeEach
    void setup() throws Throwable {
        this.aspect = new CallMonitoringAspect();
        this.joinPoint = Mockito.mock(ProceedingJoinPoint.class);
        given(this.joinPoint.toShortString()).willReturn("execution(ClinicService.findAll())");
        given(this.joinPoint.proceed()).willReturn("result");
    }

    @Test
    void testIsEnabledByDefault() {
        assertThat(aspect.isEnabled()).isTrue();
        assertThat(aspect.getCallCount()).isZero();
        assertThat(aspect.getCallTime()).isZero();
    }

    @Test
    void testInvokeMonitorsCallsWhenEnabled() throws Throwable {
        assertThat(aspect.invoke(joinPoint)).isEqualTo("result");
        assertThat(aspect.invoke(joinPoint)).isEqualTo("result");

        verify(joinPoint, Mockito.times(2)).proceed();
        assertThat(aspect.getCallCount()).isEqualTo(2);
        assertThat(aspect.getCallTime()).isNotNegative();
    }

    @Test
    void testInvokeDoesNotMonitorCallsWhenDisabled() throws Throwable {
        aspect.setEnabled(false);

        assertThat(aspect.invoke(joinPoint)).isEqualTo("result");

        assertThat(aspect.isEnabled()).isFalse();
        assertThat(aspect.getCallCount()).isZero();
        assertThat(aspect.getCallTime()).isZero();
    }

    @Test
    void testInvokeCountsCallsThatThrow() throws Throwable {
        given(joinPoint.proceed()).willThrow(new IllegalStateException("boom"));

        assertThatIllegalStateException().isThrownBy(() -> aspect.invoke(joinPoint));

        assertThat(aspect.getCallCount()).isEqualTo(1);
    }

    @Test
    void testResetClearsStatistics() throws Throwable {
        aspect.invoke(joinPoint);
        assertThat(aspect.getCallCount()).isEqualTo(1);

        aspect.reset();

        assertThat(aspect.getCallCount()).isZero();
        assertThat(aspect.getCallTime()).isZero();
    }
}
