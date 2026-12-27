# Changelog

All notable changes, plus some that are only notable to us.

## 0.25: Less noise, more wrist

- The source app now wears brackets: `[WhatsApp]`. Your wrist can tell who's delivering the gossip from the gossip itself. ([`6522d5a`](https://github.com/0x49D1/WristTranslit/commit/6522d5a7725ecf99e6921f5e13485550abb295c0))
- `ფ` is now `f`. The official spelling gave us `inpormatsia`, which sounds like information with a head cold. ([`821aa32`](https://github.com/0x49D1/WristTranslit/commit/821aa327a120dbd372856f33a0df4b532ed057ba))
- Links shrink to `[link]`. No more scrolling through three screens of `?utm_source=` to find out it was a cat video. ([`821aa32`](https://github.com/0x49D1/WristTranslit/commit/821aa327a120dbd372856f33a0df4b532ed057ba))
- A small fix so the Gradle build passes on GitHub. It was being picky about Android 10, bless it. ([`79c484f`](https://github.com/0x49D1/WristTranslit/commit/79c484f191f524282d09082492cd3f6e66a5f992))

## 0.24: The first one you can actually download

Versions 0.1 to 0.23 all happened in one very long day. They are survived by this release.

### Your wrist can read now
- Your watch saw `გამარჯობა` and drew a row of tiny empty boxes. Now it says `gamarjoba`. The boxes have been let go. ([`ecb99c5`](https://github.com/0x49D1/WristTranslit/commit/ecb99c5d805fd1211b12ac481ddb1d96c82c7341))
- Armenian, Hebrew, Arabic and friends get the Latin treatment too. Mixed messages are fine: we only touch what needs touching. ([`09dec6b`](https://github.com/0x49D1/WristTranslit/commit/09dec6b606dbfe1df09e20ae1798230094fb7c5b))
- Persian and Urdu letters got their own spellings. Azerbaijani `ə` becomes `e`, because watch fonts have never heard of it. ([`925d6c7`](https://github.com/0x49D1/WristTranslit/commit/925d6c7d04e8f172770baaf13e85fc1b45eb42aa), [`1042ad5`](https://github.com/0x49D1/WristTranslit/commit/1042ad5a439a58375a8f636684fda58ebbc8d1cf))
- Emoji your watch can't draw become words. `[fire]` is still fire. ([`ecb99c5`](https://github.com/0x49D1/WristTranslit/commit/ecb99c5d805fd1211b12ac481ddb1d96c82c7341))

### Pick your watch
- One tap for COROS, Garmin or Suunto. Based on what they claim to support, and we take them at their word until a tester proves otherwise. ([`4e5120c`](https://github.com/0x49D1/WristTranslit/commit/4e5120c33d92aa6e59445cb38fe2667654ec2b8c), [`43c17e2`](https://github.com/0x49D1/WristTranslit/commit/43c17e20d10d088ca115739eda0047dd669d7168), [`b62accd`](https://github.com/0x49D1/WristTranslit/commit/b62accdf76ddf24f23f35dab99ac4805456d109a))
- Own something else? "Test what my watch can draw" lets it confess. ([`4e5120c`](https://github.com/0x49D1/WristTranslit/commit/4e5120c33d92aa6e59445cb38fe2667654ec2b8c))

### Politeness
- Copies leave your phone after 10 seconds, like a good guest. ([`bfb87b9`](https://github.com/0x49D1/WristTranslit/commit/bfb87b9cd2e8a0f20557894c2257c7cb99d0ae7a))
- Banking apps can show the title only, so your wrist doesn't announce your balance to the whole bus. ([`704e5f4`](https://github.com/0x49D1/WristTranslit/commit/704e5f4693d31b8a1920d516079f338cb11bbbbd), [`0a5871c`](https://github.com/0x49D1/WristTranslit/commit/0a5871c8b4ebde247e53523c57d42552e94e4c84))
- Progress bars are ignored. Nobody needs "Downloading 47%" tapping them on the arm. ([`25827d4`](https://github.com/0x49D1/WristTranslit/commit/25827d445e712c672fbecca0504d86531f3d5666))
- Sending "ok" twice now arrives twice. Deep, we know. ([`704e5f4`](https://github.com/0x49D1/WristTranslit/commit/704e5f4693d31b8a1920d516079f338cb11bbbbd))

### Looks
- A tutorial that explains the scary Android permission before Android scares you with it. ([`708ece7`](https://github.com/0x49D1/WristTranslit/commit/708ece796149a2059e61416ca41b1688ca5f121e), [`e898ab0`](https://github.com/0x49D1/WristTranslit/commit/e898ab0ae94dcecfb4f87dfc5c85baa197b0240d))
- Seven interface languages. Translations are homemade: if something reads like a confused robot wrote it, one did. Please tell us. ([`925d6c7`](https://github.com/0x49D1/WristTranslit/commit/925d6c7d04e8f172770baaf13e85fc1b45eb42aa))
- A new icon. The old one was a thin circle having an identity crisis. ([`eb11700`](https://github.com/0x49D1/WristTranslit/commit/eb1170068633ce5a5b2b0375b021dba567332704), [`db06ee9`](https://github.com/0x49D1/WristTranslit/commit/db06ee90f2968486f23b5690538b325a01cf83e1))

### Fine print, not joking
This is a pre-release. Basic Georgian conversion has worked on a COROS PACE 4; the newer features and the watch presets still need testing on real watches.
