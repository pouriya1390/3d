package com.example.engine

object EarthShaders {

    // Vertex shader for 3D Earth shells and flat cutaway cross-section planes
    const val SURFACE_VERTEX = """
        uniform mat4 uMVPMatrix;
        uniform mat4 uModelMatrix;
        attribute vec3 aPosition;
        attribute vec3 aNormal;
        varying vec3 vWorldPos;
        varying vec3 vLocalPos;
        varying vec3 vWorldNormal;
        void main() {
            vLocalPos = aPosition;
            vec4 world = uModelMatrix * vec4(aPosition, 1.0);
            vWorldPos = world.xyz;
            vWorldNormal = normalize((uModelMatrix * vec4(aNormal, 0.0)).xyz);
            gl_Position = uMVPMatrix * vec4(aPosition, 1.0);
        }
    """

    // Fragment shader rendering realistic procedural continents, oceans, ice caps,
    // mantle magma convection, liquid outer core swirl, solid metallic inner core, and highlight glow.
    const val SURFACE_FRAGMENT = """
        precision mediump float;
        varying vec3 vWorldPos;
        varying vec3 vLocalPos;
        varying vec3 vWorldNormal;

        uniform vec3 uCameraPos;
        uniform vec3 uLightDir;
        uniform float uTime;
        uniform int uMaterialType; // 0=EarthCrustOuter, 1=CrustCut, 2=Mantle, 3=OuterCore, 4=InnerCore
        uniform float uSelected;   // 0..1 emissive highlight
        uniform float uIsCutFace;  // 0=curved shell, 1=flat cut face
        uniform float uDimmed;     // 0..1 subtle dimming when another layer is selected
        uniform float uShowShadowBand; // 0..1 S-wave shadow zone indicator on Wave Lab far side

        float hash31(vec3 p) {
            p = fract(p * 0.3183099 + vec3(0.1, 0.2, 0.3));
            p *= 17.0;
            return fract(p.x * p.y * p.z * (p.x + p.y + p.z));
        }

        float noise3(vec3 x) {
            vec3 i = floor(x);
            vec3 f = fract(x);
            f = f * f * (3.0 - 2.0 * f);
            return mix(
                mix(mix(hash31(i + vec3(0,0,0)), hash31(i + vec3(1,0,0)), f.x),
                    mix(hash31(i + vec3(0,1,0)), hash31(i + vec3(1,1,0)), f.x), f.y),
                mix(mix(hash31(i + vec3(0,0,1)), hash31(i + vec3(1,0,1)), f.x),
                    mix(hash31(i + vec3(0,1,1)), hash31(i + vec3(1,1,1)), f.x), f.y),
                f.z
            );
        }

        float fbm(vec3 p) {
            float v = 0.0;
            float a = 0.52;
            for (int i = 0; i < 4; i++) {
                v += a * noise3(p);
                p = p * 2.07 + vec3(1.7, -2.3, 0.9);
                a *= 0.48;
            }
            return v;
        }

        void main() {
            vec3 N = normalize(vWorldNormal);
            vec3 V = normalize(uCameraPos - vWorldPos);
            vec3 L = normalize(uLightDir);
            float ndl = max(dot(N, L), 0.0);
            float diffuse = 0.36 + 0.64 * ndl;
            float rim = pow(1.0 - max(dot(N, V), 0.0), 3.0);
            vec3 H = normalize(L + V);
            float spec = pow(max(dot(N, H), 0.0), 32.0);
            float rLen = length(vLocalPos);

            vec3 baseColor = vec3(0.1, 0.3, 0.5);
            vec3 emissive = vec3(0.0);

            if (uMaterialType == 0) {
                // Earth outer surface: procedural oceans, landmasses, mountains, ice caps & cyan rim
                vec3 p = normalize(vLocalPos) * 2.75;
                float n = fbm(p + vec3(0.4, 0.1, -0.3));
                float detail = fbm(p * 2.6 + vec3(2.1));
                float lat = abs(normalize(vLocalPos).y);

                vec3 deepOcean = vec3(0.025, 0.085, 0.185);
                vec3 shallowOcean = vec3(0.055, 0.245, 0.39);
                vec3 landLow = vec3(0.095, 0.26, 0.245);
                vec3 landHigh = vec3(0.24, 0.34, 0.28);
                vec3 iceColor = vec3(0.66, 0.84, 0.92);

                float coastMask = smoothstep(0.495, 0.525, n);
                float shallowMask = smoothstep(0.43, 0.505, n);
                vec3 ocean = mix(deepOcean, shallowOcean, shallowMask);
                vec3 land = mix(landLow, landHigh, smoothstep(0.45, 0.72, detail));
                baseColor = mix(ocean, land, coastMask);

                // Subtle glowing tectonic/coast outline
                float coastEdge = exp(-pow((n - 0.51) * 32.0, 2.0));
                emissive += vec3(0.10, 0.62, 0.78) * coastEdge * 0.28;

                // Polar ice
                float iceMask = smoothstep(0.79, 0.92, lat + (detail - 0.5) * 0.14);
                baseColor = mix(baseColor, iceColor, iceMask);

                // Subtle lat/lon scientific grid on oceans
                vec3 dir = normalize(vLocalPos);
                float latLine = abs(fract(dir.y * 6.0) - 0.5);
                float lonAngle = atan(dir.z, dir.x + 1e-5) * 3.8197; // 12/pi
                float lonLine = abs(fract(lonAngle) - 0.5);
                float grid = (1.0 - smoothstep(0.47, 0.495, max(latLine, lonLine)));
                emissive += vec3(0.14, 0.74, 0.92) * grid * 0.09 * (1.0 - coastMask * 0.6);

                // Ocean specular glint + atmospheric rim
                baseColor = baseColor * diffuse + vec3(0.32, 0.78, 0.95) * spec * (1.0 - coastMask) * 0.38;
                emissive += vec3(0.15, 0.78, 0.91) * rim * 0.52;

                // Optional S-wave shadow zone band (103° to 180° from North Pole epicenter)
                if (uShowShadowBand > 0.01) {
                    float cosTheta = normalize(vLocalPos).y; // +1 at epicenter, -1 at antipode
                    // cos(103°) ≈ -0.225
                    float shadowMask = smoothstep(-0.18, -0.28, cosTheta);
                    float stripe = 0.5 + 0.5 * sin((vLocalPos.y * 28.0) - uTime * 2.5);
                    vec3 bandColor = mix(vec3(0.55, 0.14, 0.24), vec3(0.95, 0.38, 0.22), stripe * 0.45);
                    baseColor = mix(baseColor, bandColor, shadowMask * 0.42 * uShowShadowBand);
                    emissive += vec3(0.85, 0.25, 0.28) * shadowMask * 0.12 * uShowShadowBand;
                }
            } else if (uMaterialType == 1) {
                // Crust cut cross-section
                float speckle = noise3(vLocalPos * 26.0);
                baseColor = mix(vec3(0.18, 0.34, 0.44), vec3(0.30, 0.58, 0.68), speckle);
                baseColor *= diffuse;
                emissive += vec3(0.10, 0.45, 0.56) * 0.25;
            } else if (uMaterialType == 2) {
                // Mantle: deep crimson near core boundary -> blazing magma orange mid -> dark rock near Moho
                float t = clamp((rLen - 0.545) / (0.92 - 0.545), 0.0, 1.0);
                float flow = fbm(vLocalPos * 5.2 + vec3(0.0, uTime * 0.09, uTime * 0.05));
                vec3 lowerMantle = vec3(0.95, 0.28, 0.08);
                vec3 midMantle = vec3(0.92, 0.44, 0.14);
                vec3 upperMantle = vec3(0.48, 0.16, 0.09);
                vec3 col = mix(lowerMantle, midMantle, smoothstep(0.0, 0.55, t));
                col = mix(col, upperMantle, smoothstep(0.55, 1.0, t));
                col *= (0.76 + 0.48 * flow);
                baseColor = col * (0.62 + 0.38 * ndl);
                emissive += col * (0.28 + 0.25 * (1.0 - t));
            } else if (uMaterialType == 3) {
                // Outer Core: glowing swirling molten golden-amber metal
                float swirl = fbm(vLocalPos * 7.5 + vec3(uTime * 0.18, -uTime * 0.14, uTime * 0.11));
                float t = clamp((rLen - 0.24) / (0.545 - 0.24), 0.0, 1.0);
                vec3 hotInner = vec3(1.0, 0.86, 0.40);
                vec3 moltenOuter = vec3(1.0, 0.52, 0.12);
                vec3 col = mix(hotInner, moltenOuter, t * 0.72 + (1.0 - swirl) * 0.28);
                baseColor = col * (0.75 + 0.25 * ndl);
                emissive += col * (0.48 + 0.22 * swirl);
            } else {
                // Inner Core: radiant solid metallic gold-white sphere
                float shimmer = fbm(vLocalPos * 14.0 + vec3(uTime * 0.06));
                vec3 coreCenter = vec3(1.0, 0.97, 0.84);
                vec3 coreRim = vec3(1.0, 0.78, 0.30);
                baseColor = mix(coreRim, coreCenter, 0.55 + 0.35 * shimmer);
                emissive += baseColor * 0.85 + vec3(1.0, 0.90, 0.58) * rim * 0.45;
            }

            // Thin luminous boundary ring lines on cut faces for unmistakable layer separation
            if (uIsCutFace > 0.5) {
                float dMoho = abs(rLen - 0.92);
                float dCmb = abs(rLen - 0.545);
                float dIcb = abs(rLen - 0.24);
                float line = smoothstep(0.011, 0.002, min(dMoho, min(dCmb, dIcb)));
                emissive += vec3(0.95, 0.97, 1.0) * line * 0.38;
            }

            // Interactive selection highlight
            if (uSelected > 0.01) {
                float pulse = 0.65 + 0.35 * sin(uTime * 4.5);
                emissive += vec3(0.22, 0.86, 1.0) * (0.30 + 0.22 * rim) * uSelected * pulse;
            }

            vec3 finalColor = baseColor + emissive;
            finalColor = mix(finalColor, finalColor * 0.38, uDimmed);
            gl_FragColor = vec4(clamp(finalColor, 0.0, 1.0), 1.0);
        }
    """

    // Atmospheric Fresnel glow shell
    const val ATMOSPHERE_VERTEX = """
        uniform mat4 uMVPMatrix;
        uniform mat4 uModelMatrix;
        attribute vec3 aPosition;
        attribute vec3 aNormal;
        varying vec3 vWorldPos;
        varying vec3 vWorldNormal;
        void main() {
            vec4 world = uModelMatrix * vec4(aPosition, 1.0);
            vWorldPos = world.xyz;
            vWorldNormal = normalize((uModelMatrix * vec4(aNormal, 0.0)).xyz);
            gl_Position = uMVPMatrix * vec4(aPosition, 1.0);
        }
    """

    const val ATMOSPHERE_FRAGMENT = """
        precision mediump float;
        varying vec3 vWorldPos;
        varying vec3 vWorldNormal;
        uniform vec3 uCameraPos;
        uniform vec3 uGlowColor;
        uniform float uIntensity;
        void main() {
            vec3 N = normalize(vWorldNormal);
            vec3 V = normalize(uCameraPos - vWorldPos);
            float rim = pow(1.0 - max(dot(N, V), 0.0), 3.6);
            float alpha = clamp(rim * uIntensity, 0.0, 0.82);
            gl_FragColor = vec4(uGlowColor, alpha);
        }
    """

    // Translucent wave shell / pulse shader for P, S, and Surface wave fronts
    const val SIMPLE_COLOR_VERTEX = """
        uniform mat4 uMVPMatrix;
        attribute vec3 aPosition;
        void main() {
            gl_Position = uMVPMatrix * vec4(aPosition, 1.0);
            gl_PointSize = 10.0;
        }
    """

    const val SIMPLE_COLOR_FRAGMENT = """
        precision mediump float;
        uniform vec4 uColor;
        void main() {
            gl_FragColor = uColor;
        }
    """

    // Point shader for starfield + glowing seismic particles
    const val POINT_VERTEX = """
        uniform mat4 uMVPMatrix;
        uniform float uPointSize;
        attribute vec3 aPosition;
        attribute float aAlpha;
        varying float vAlpha;
        void main() {
            vAlpha = aAlpha;
            gl_Position = uMVPMatrix * vec4(aPosition, 1.0);
            gl_PointSize = uPointSize * (0.65 + 0.6 * aAlpha);
        }
    """

    const val POINT_FRAGMENT = """
        precision mediump float;
        uniform vec3 uColor;
        varying float vAlpha;
        void main() {
            vec2 c = gl_PointCoord - vec2(0.5);
            float d = length(c);
            if (d > 0.5) discard;
            float glow = smoothstep(0.5, 0.04, d);
            gl_FragColor = vec4(uColor, glow * vAlpha);
        }
    """
}
