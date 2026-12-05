# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## 0.6.0

### Changed

- Better support for major/minor version for compile SDK
- Preliminary support for Android KMP library modules

## 0.5.0

### Changed

- Remove ktfmt and sort-dependencies plugins, use `kempt` instead

## 0.4.0

### Changed
 
- Reworked the `publish` DSL to make it easier to configure features around validating and documentation for artifacts
  you want to publish.

## 0.3.0

### Added

- Add WIP plugins for Android app (`dev.whosnickdoglio.convention.android.app`), Android Library (
  `dev.whosnickdoglio.convention.android.library`) and KMP projects (`dev.whosnickdoglio.convention.kmp`)
- Expose configuration for enabling code coverage dependency guard and compose guard. 

### Changed
- Update to use Detekt 2 alphas 

## 0.2.0

## Changed

- Remove Spotless in favor of ktfmt-gradle

## 0.1

### Added

- `dev.whosnickdoglio.convention.kotlin` and `dev.whosnickdoglio.convention.gradle` plugins that setup common linting
  and JVM configurations
