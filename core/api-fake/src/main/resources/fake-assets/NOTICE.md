# Sample speech and pictures

For staging builds and tests only. Never ship these files in a production build: real recordings replace them.

## Speech: `audio/v1/*.m4a`

Synthetic speech, generated offline on a developer machine. No person was recorded for these files; the voices were
trained on recordings of real speakers.

- Model: Kokoro-82M-v1.1-zh by hexgrad, revision `01e7505bd6a7a2ac4975463114c3a7650a9f7218`,
  https://huggingface.co/hexgrad/Kokoro-82M-v1.1-zh
- License of the model and its voices: Apache License 2.0, https://www.apache.org/licenses/LICENSE-2.0
- Voices: `zf_001` (every file), `zm_010` (the second speaker of `d_*.m4a`)
- Chinese training data, as the model page states: "freely and permissively granted to us by LongMaoData"
- Other training data: the model page also states that about 3 hours of crowdsourced synthetic English speech were
  used. The page of the base model, Kokoro-82M v1.0, lists synthetic audio from closed TTS models of large providers
- Changes: cut out of a longer sentence, loudness set, encoded as AAC

The model, the voices and the tools are not in this repository. How to make the files again, with the full scripts:
`docs/features/lesson/plans/T-005-nguon-file-mau-staging.md`, section 3.1.

## Pictures: `images/v1/*.webp`

Drawn for this project, rendered from `docs/features/lesson/design/handoff/picture_*.svg`.
