#!/usr/bin/env bash
set -euo pipefail
root=$(cd "$(dirname "$0")/.." && pwd)
cd "$root"
python3 scripts/check-native-jni.py --mode host
exec ./scripts/gradle.sh --offline :app:testDebugUnitTest \
  --tests "io.reader.rebuild.NativeCoreTest" \
  --tests "io.reader.rebuild.CoreRuntimeActorCancelRaceTest" \
  --tests "io.reader.rebuild.M1RecoveryTest" \
  --tests "io.reader.rebuild.M1M2ReadingRecoveryTest" \
  --tests "io.reader.rebuild.M2CoordinatorTest" \
  --tests "io.reader.rebuild.M2HostNetworkTest" \
  --tests "io.reader.rebuild.M2SourceV9Test" \
  --tests "io.reader.rebuild.Wave3AHttpClientTest" \
  --tests "io.reader.rebuild.Wave3ASourceImportTest" \
  --tests "io.reader.rebuild.ReaderM4PreviewBindingTest" \
  --tests "io.reader.rebuild.ReaderM4RollbackAuthorizationTest" \
  --tests "io.reader.rebuild.ReaderM4PhysicalRollbackIntegrationTest"
