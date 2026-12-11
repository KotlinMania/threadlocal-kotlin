const fs = require('fs');
const path = require('path');

function KW_Framework(config, fileList) {
  // This controller is instantiated and set during the preprocessor phase.
  const controller = config.__karmaWebpackController;
  const commonsPath = path.join(controller.outputPath, 'commons.js');
  const runtimePath = path.join(controller.outputPath, 'runtime.js');

  // make sure tmp folder exists
  if (!fs.existsSync(controller.outputPath)) {
    fs.mkdirSync(controller.outputPath);
  }

  // create dummy files for commons.js and runtime.js so they get included by karma
  fs.closeSync(fs.openSync(commonsPath, 'w'));
  fs.closeSync(fs.openSync(runtimePath, 'w'));

  const normalize = (p) => p.replace(/\\/g, '/');

  // On Windows, karma-maintained's FileList._glob passes backslash-normalized
  // patterns to glob@11+ without windowsPathsNoEscape and returns backslash
  // File.path values that fail to match Karma's forward-slash /absolute URLs.
  if (
    process.platform === 'win32' &&
    fileList &&
    typeof fileList._glob === 'function' &&
    !fileList.__kwPatchedGlob
  ) {
    fileList.__kwPatchedGlob = true;
    const globLib = require('glob');
    fileList._glob = function patchedGlob(pattern) {
      const raw = String(pattern);
      const normalized = normalize(raw);
      const root = path.parse(raw).root || '/';
      const found = globLib
        .sync(normalized, {
          cwd: root,
          follow: true,
          nodir: true,
          absolute: true,
          windowsPathsNoEscape: true,
        })
        .map(normalize);
      return { found, statCache: null };
    };
  }

  // register for karma
  config.files.unshift({
    pattern: normalize(commonsPath),
    included: true,
    served: true,
    watched: false,
  });
  config.files.unshift({
    pattern: normalize(runtimePath),
    included: true,
    served: true,
    watched: false,
  });
}

KW_Framework.$inject = ['config', 'fileList'];

module.exports = KW_Framework;
