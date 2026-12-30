import { cp, mkdir, readdir, rm, writeFile } from 'node:fs/promises';
import path from 'node:path';
import * as sass from 'sass';
import * as esbuild from 'esbuild';

const rootDir = process.cwd();
const srcDir = path.join(rootDir, 'src');
const distDir = path.join(rootDir, 'target', 'dist');
const nodeModulesDir = path.join(rootDir, 'node_modules');

async function walkFiles(dir) {
    const entries = await readdir(dir, { withFileTypes: true });
    const files = [];
    for (const entry of entries) {
        const fullPath = path.join(dir, entry.name);
        if (entry.isDirectory()) {
            files.push(...await walkFiles(fullPath));
        } else {
            files.push(fullPath);
        }
    }
    return files;
}

async function buildCss() {
    const result = sass.compile(path.join(srcDir, 'scss', 'petclinic.scss'), {
        loadPaths: [path.join(nodeModulesDir, 'bootstrap', 'scss')],
        style: 'compressed',
        silenceDeprecations: ['import', 'global-builtin', 'color-functions', 'if-function']
    });
    const outDir = path.join(distDir, 'css');
    await mkdir(outDir, { recursive: true });
    await writeFile(path.join(outDir, 'petclinic.css'), result.css, 'utf8');
}

async function buildScriptsAndTemplates() {
    const scriptsSrc = path.join(srcDir, 'scripts');
    const files = await walkFiles(scriptsSrc);
    const jsFiles = files.filter((file) => file.endsWith('.js'));
    const htmlFiles = files.filter((file) => file.endsWith('.html'));

    if (jsFiles.length > 0) {
        await esbuild.build({
            entryPoints: jsFiles,
            outdir: path.join(distDir, 'scripts'),
            outbase: scriptsSrc,
            minify: true,
            target: ['es2015']
        });
    }

    for (const htmlFile of htmlFiles) {
        const rel = path.relative(scriptsSrc, htmlFile);
        const dest = path.join(distDir, 'scripts', rel);
        await mkdir(path.dirname(dest), { recursive: true });
        await cp(htmlFile, dest);
    }
}

async function copyStaticAssets() {
    await cp(path.join(srcDir, 'fonts'), path.join(distDir, 'fonts'), { recursive: true });
    await cp(path.join(srcDir, 'images'), path.join(distDir, 'images'), { recursive: true });
}

async function copyVendorAssets() {
    const vendorCopies = [
        ['angular/angular.min.js', 'vendor/angular/angular.min.js'],
        ['@uirouter/angularjs/release/angular-ui-router.min.js', 'vendor/angular-ui-router/angular-ui-router.min.js'],
        ['bootstrap/dist/js/bootstrap.bundle.min.js', 'vendor/bootstrap/js/bootstrap.bundle.min.js'],
        ['font-awesome/css/font-awesome.min.css', 'vendor/font-awesome/css/font-awesome.min.css'],
        ['font-awesome/fonts', 'vendor/font-awesome/fonts']
    ];

    for (const [srcRel, destRel] of vendorCopies) {
        const srcPath = path.join(nodeModulesDir, srcRel);
        const destPath = path.join(distDir, destRel);
        await mkdir(path.dirname(destPath), { recursive: true });
        await cp(srcPath, destPath, { recursive: true });
    }
}

await rm(distDir, { recursive: true, force: true });
await mkdir(distDir, { recursive: true });
await Promise.all([
    buildCss(),
    buildScriptsAndTemplates(),
    copyStaticAssets(),
    copyVendorAssets()
]);
console.log('Built AngularJS client assets into target/dist');
